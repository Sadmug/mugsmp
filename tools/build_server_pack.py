"""Build dist/MugSMP-S3-server.zip: the files a dedicated server needs.

The archive holds mods/ (every mod except the client-only ones), config/,
defaultconfigs/ and kubejs/. Unzip it at the root of a NeoForge 1.21.1 server.

Jars are taken from a Prism Launcher test instance when it already has them
(their hash is checked), and downloaded from the address in the pack
otherwise. With --no-download nothing is fetched: the missing jars are listed.

Usage:  python tools/build_server_pack.py [--no-download] [instance name]
"""
import hashlib, os, sys, tomllib, urllib.request, zipfile

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
args = [a for a in sys.argv[1:] if not a.startswith("--")]
download = "--no-download" not in sys.argv
name = args[0] if args else "MugSMP-S3-test"
local = os.path.join(os.environ.get("APPDATA", ""), "PrismLauncher", "instances", name, "minecraft", "mods")
cache = os.path.join(REPO, "dist", "server-cache")
out = os.path.join(REPO, "dist", "MugSMP-S3-server.zip")


def digest(path, kind):
    h = hashlib.new(kind)
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(1 << 20), b""):
            h.update(block)
    return h.hexdigest()


mods, missing = [], []
for entry in sorted(os.listdir(os.path.join(REPO, "mods"))):
    if entry.endswith(".jar"):
        mods.append((entry, os.path.join(REPO, "mods", entry)))
        continue
    if not entry.endswith(".pw.toml"):
        continue
    with open(os.path.join(REPO, "mods", entry), "rb") as f:
        meta = tomllib.load(f)
    if meta.get("side") == "client":
        continue
    dl = meta["download"]
    found = None
    for folder in (local, cache):
        path = os.path.join(folder, meta["filename"])
        if os.path.isfile(path) and digest(path, dl["hash-format"]) == dl["hash"]:
            found = path
            break
    if not found and download and dl.get("url"):
        os.makedirs(cache, exist_ok=True)
        req = urllib.request.Request(dl["url"], headers={"User-Agent": "mugsmp-server-pack/1.0"})
        data = urllib.request.urlopen(req, timeout=300).read()
        if hashlib.new(dl["hash-format"], data).hexdigest() != dl["hash"]:
            sys.exit(f"Empreinte incorrecte pour {meta['filename']}.")
        found = os.path.join(cache, meta["filename"])
        with open(found, "wb") as f:
            f.write(data)
        print("telecharge", meta["filename"])
    if found:
        mods.append((meta["filename"], found))
    else:
        missing.append((meta["filename"], dl.get("url", "CurseForge, a telecharger a la main")))

if missing:
    print(f"{len(missing)} fichier(s) manquant(s), archive non construite :")
    for filename, url in missing:
        print("  ", filename, "<-", url)
    sys.exit(1)

os.makedirs(os.path.dirname(out), exist_ok=True)
with zipfile.ZipFile(out, "w", zipfile.ZIP_STORED) as z:
    for filename, path in mods:
        z.write(path, "mods/" + filename)
    extra = 0
    for folder in ("config", "defaultconfigs", "kubejs"):
        for base, _, files in os.walk(os.path.join(REPO, folder)):
            for f in files:
                full = os.path.join(base, f)
                z.write(full, os.path.relpath(full, REPO).replace(os.sep, "/"))
                extra += 1
print(f"{len(mods)} mods, {extra} fichiers de configuration")
print(f"{out} ({os.path.getsize(out) / 1e6:.0f} Mo)")
