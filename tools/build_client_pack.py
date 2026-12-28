"""Build the Prism test .mrpack from the checked Packwiz index (Python 3.11+).
Uses a populated instance and the server cache for file sizes and secondary hashes.
"""
from pathlib import Path
import hashlib
import json
import os
import shutil
import tomllib
import zipfile

ROOT = Path(__file__).resolve().parents[1]
DIST = ROOT / "dist"
PACK = ROOT / "MugSMP-S3-test.mrpack"


def instance(name):
    base = Path(os.environ["APPDATA"]) / "PrismLauncher/instances"
    if not name or Path(name).name != name or name in (".", ".."):
        raise ValueError("Invalid instance name")
    for folder in ("minecraft", ".minecraft"):
        game = base / name / folder
        if (game / "mods").is_dir():
            return game
    raise FileNotFoundError(base / name)


def digest(path, kind="sha256"):
    with path.open("rb") as f:
        return hashlib.file_digest(f, kind).hexdigest()


def sources():
    pack = tomllib.loads((ROOT / "pack.toml").read_text(encoding="utf-8"))
    index = ROOT / pack["index"]["file"]
    if digest(index) != pack["index"]["hash"]:
        raise ValueError("Index obsolète, lancer packwiz refresh")
    files = tomllib.loads(index.read_text(encoding="utf-8"))["files"]
    for entry in files:
        p = ROOT / entry["file"]
        if not p.resolve().is_relative_to(ROOT) or digest(p) != entry["hash"]:
            raise ValueError(f"{p} ne correspond pas à index.toml")
    return pack, files


def download_url(meta):
    # Keep the repository's Packwiz export layout. FTB and CurseForge
    # dependencies are overrides, only Modrinth files use download links.
    url = meta["download"].get("url", "")
    return url if url.startswith("https://cdn.modrinth.com/") else None


def build(game):
    pack, entries = sources()
    files = []
    DIST.mkdir(exist_ok=True)
    tmp = DIST / (PACK.name + ".tmp")
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as z:
        for entry in entries:
            path = Path(entry["file"])
            if not entry.get("metafile"):
                z.write(ROOT / path, "overrides/" + path.as_posix())
                continue
            meta = tomllib.loads((ROOT / path).read_text(encoding="utf-8"))
            path = path.with_name(meta["filename"])
            dl = meta["download"]
            candidates = [game / path, DIST / "server-cache" / path.name]
            src = next((p for p in candidates if p.is_file()
                        and digest(p, dl["hash-format"]) == dl["hash"]), None)
            if not src:
                raise ValueError(f"Fichier absent ou incorrect dans Prism et le cache : {path}")
            url = download_url(meta)
            if not url:
                # Cette archive ne sert qu'aux joueurs : le serveur a la sienne, qui trie par côté.
                if meta["side"] == "server":
                    raise ValueError(f"Vérifier le côté de cette dépendance intégrée : {path}")
                z.write(src, "overrides/" + path.as_posix())
                continue
            files.append({
                "path": path.as_posix(), "fileSize": src.stat().st_size,
                "hashes": {k: digest(src, k) for k in ("sha1", "sha512")},
                "downloads": [url],
                "env": {side: "required" if meta["side"] in ("both", side) else "unsupported"
                        for side in ("client", "server")},
            })
        manifest = {"formatVersion": 1, "game": "minecraft", "versionId": pack["version"],
                    "name": pack["name"], "dependencies": pack["versions"], "files": files}
        z.writestr("modrinth.index.json", json.dumps(manifest, indent=2))
    tmp.replace(PACK)
    shutil.copyfile(PACK, DIST / PACK.name)
    print(PACK, len(files), "références,", len(entries) - len(files), "fichiers intégrés")


if __name__ == "__main__":
    import sys
    build(instance(sys.argv[1] if len(sys.argv) > 1 else "MugSMP-S3-test"))
