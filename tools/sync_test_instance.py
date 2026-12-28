"""Synchronise une instance de test Prism avec le .mrpack local vérifié.

python tools/sync_test_instance.py [--check] [MugSMP-S3-test]
Fermer Minecraft avant toute écriture. Sauvegardes dans dist/backups/.
"""
import argparse
from datetime import datetime
import hashlib
import json
from pathlib import Path
import shutil
import tempfile
import tomllib
import urllib.request
import zipfile

from build_client_pack import DIST, PACK, ROOT, digest, download_url, instance, sources


def verify(z):
    pack, entries = sources()
    manifest = json.loads(z.read("modrinth.index.json"))
    links = {f["path"]: f for f in manifest["files"]}
    if (manifest["dependencies"] != pack["versions"] or manifest["versionId"] != pack["version"]
            or len(links) != len(manifest["files"])):
        raise ValueError("Versions ou fichiers incohérents")
    expected = {"modrinth.index.json"}
    wanted = {}
    for entry in entries:
        path = Path(entry["file"])
        if (path.parts[0] not in ("config", "mods", "kubejs", "resourcepacks", "defaultconfigs")
                and entry["file"] != "packwiz-installer-bootstrap.jar"):
            raise ValueError(path)
        if entry.get("metafile"):
            meta = tomllib.loads((ROOT / path).read_text(encoding="utf-8"))
            path = path.with_name(meta["filename"])
            dl = meta["download"]
            url = download_url(meta)
            if url:
                link = links.pop(path.as_posix(), None)
                env = {side: "required" if meta["side"] in ("both", side) else "unsupported"
                       for side in ("client", "server")}
                if (not link or link["hashes"][dl["hash-format"]] != dl["hash"]
                        or link["downloads"] != [url] or link["env"] != env):
                    raise ValueError(f"Archive obsolète : {path}")
            else:
                name = "overrides/" + path.as_posix()
                expected.add(name)
                if meta["side"] == "server" or hashlib.new(dl["hash-format"], z.read(name)).hexdigest() != dl["hash"]:
                    raise ValueError(f"Dépendance intégrée obsolète : {path}")
            if meta["side"] != "server":
                wanted[path] = (dl["hash-format"], dl["hash"], url)
        else:
            name = "overrides/" + path.as_posix()
            expected.add(name)
            if name not in z.namelist() or hashlib.sha256(z.read(name)).hexdigest() != entry["hash"]:
                raise ValueError(f"Archive obsolète : {name}")
            wanted[path] = ("sha256", entry["hash"], None)
    if links or expected != set(z.namelist()) or len(expected) != len(z.namelist()):
        raise ValueError("Contenu du .mrpack différent de l'index")
    return wanted


def options(game, z, new_packs):
    path = game / "options.txt"
    if not path.is_file():
        return None
    original = path.read_bytes()
    lines = original.decode("utf-8").splitlines(keepends=True)
    for i, line in enumerate(lines):
        value = line.rstrip("\r\n")
        if value == "key_iris.keybind.reload:key.keyboard.r":
            lines[i] = line.replace("key.keyboard.r", "key.keyboard.unknown")
        elif value.startswith("resourcePacks:") and new_packs:
            defaults = z.read("overrides/config/defaultoptions/options.txt").decode().splitlines()
            enabled = next((json.loads(s.partition(":")[2]) for s in defaults if s.startswith("resourcePacks:")), [])
            active = json.loads(value.partition(":")[2])
            for pack in new_packs:
                if pack in enabled and pack not in active:
                    pos = active.index("file/Mugsmp_title") if "file/Mugsmp_title" in active else len(active)
                    active.insert(pos, pack)
            lines[i] = "resourcePacks:" + json.dumps(active, ensure_ascii=False, separators=(",", ":")) + line[len(value):]
    data = "".join(lines).encode()
    return data if data != original else None


def sync(game, check):
    DIST.mkdir(exist_ok=True)
    with zipfile.ZipFile(PACK) as z, tempfile.TemporaryDirectory(dir=DIST) as temp:
        wanted = verify(z)
        changed = []
        new_packs = []
        for p, (kind, expected, url) in wanted.items():
            dest = game / p
            if not dest.resolve().is_relative_to(game.resolve()):
                raise ValueError(dest)
            if dest.is_file() and digest(dest, kind) == expected:
                continue
            changed.append(p)
            if p.parts[0] == "resourcepacks" and url and not dest.exists():
                new_packs.append("file/" + p.name)
            if check:
                continue
            if url:
                req = urllib.request.Request(url, headers={"User-Agent": "mugsmp-sync/1.1"})
                with urllib.request.urlopen(req, timeout=300) as r:
                    data = r.read()
            else:
                data = z.read("overrides/" + p.as_posix())
            if hashlib.new(kind, data).hexdigest() != expected:
                raise ValueError(f"Empreinte incorrecte : {p}")
            (Path(temp) / p).parent.mkdir(parents=True, exist_ok=True)
            (Path(temp) / p).write_bytes(data)

        prefs = options(game, z, new_packs)
        if prefs is not None:
            changed.append(Path("options.txt"))
            (Path(temp) / "options.txt").write_bytes(prefs)

        quests = game / "config/ftbquests/quests"
        existing = list((game / "mods").glob("*.jar")) + list(quests.rglob("*.snbt"))
        obsolete = [p.relative_to(game) for p in existing if p.relative_to(game) not in wanted]
        print(f"{len(wanted)} fichiers attendus, {len(changed)} à mettre à jour, {len(obsolete)} obsolètes")
        if check or not (changed or obsolete):
            return bool(changed or obsolete)
        backup = DIST / "backups" / datetime.now().strftime("%Y%m%d-%H%M%S-%f")
        backup.mkdir(parents=True)
        print("Sauvegarde", backup)
        for p in changed + obsolete:
            dest = game / p
            if not dest.resolve().is_relative_to(game.resolve()) or dest.is_symlink():
                raise ValueError(dest)
            if dest.exists():
                (backup / p).parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(dest, backup / p)
        # Les téléchargements et toutes les copies de secours précèdent les écritures.
        for p in changed:
            dest = game / p
            dest.parent.mkdir(parents=True, exist_ok=True)
            with tempfile.NamedTemporaryFile(dir=dest.parent, delete=False) as tmp:
                tmp.write((Path(temp) / p).read_bytes())
            Path(tmp.name).replace(dest)
            print("Mis à jour", p)
        for p in obsolete:
            (game / p).unlink()
            print("Archivé", p)
        return False


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("name", nargs="?", default="MugSMP-S3-test")
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    raise SystemExit(int(sync(instance(args.name), args.check)))
