"""Bring a Prism Launcher test instance in line with dist/MugSMP-S3-test.mrpack.

Deletes mod jars the pack no longer lists, downloads the ones that are missing
(checking their SHA-512), copies the pack's config files, and deletes quest book
chapters the pack no longer has. Nothing else in
the instance is touched.

Usage:  python tools/sync_test_instance.py [instance name]
"""
import hashlib, json, os, sys, urllib.request, zipfile

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(REPO, "dist", "MugSMP-S3-test.mrpack")
name = sys.argv[1] if len(sys.argv) > 1 else "MugSMP-S3-test"
root = os.path.join(os.environ["APPDATA"], "PrismLauncher", "instances", name)
game = next((p for p in (os.path.join(root, "minecraft"), os.path.join(root, ".minecraft")) if os.path.isdir(p)), None)
if not game:
    sys.exit(f"Instance introuvable : {root}")

with zipfile.ZipFile(PACK) as z:
    index = json.loads(z.read("modrinth.index.json"))
    wanted = {f["path"]: f for f in index["files"] if f["env"]["client"] != "unsupported"}
    mods_dir = os.path.join(game, "mods")
    keep = {os.path.basename(p) for p in wanted if p.startswith("mods/")}
    keep |= {os.path.basename(n) for n in z.namelist() if n.startswith("overrides/mods/")}
    removed = [j for j in os.listdir(mods_dir) if j.endswith(".jar") and j not in keep]
    for j in removed:
        os.remove(os.path.join(mods_dir, j))
        print("retire  ", j)
    added = 0
    for path, f in sorted(wanted.items()):
        dest = os.path.join(game, *path.split("/"))
        if os.path.exists(dest):
            continue
        req = urllib.request.Request(f["downloads"][0], headers={"User-Agent": "mugsmp-sync/1.0"})
        data = urllib.request.urlopen(req, timeout=300).read()
        if hashlib.sha512(data).hexdigest() != f["hashes"]["sha512"]:
            sys.exit(f"Empreinte incorrecte pour {path}, rien n'a ete ecrit pour ce fichier.")
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        with open(dest, "wb") as out:
            out.write(data)
        added += 1
        print("ajoute  ", os.path.basename(path))
    copied = 0
    for n in z.namelist():
        if n.startswith("overrides/") and not n.endswith("/"):
            dest = os.path.join(game, *n.split("/")[1:])
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            with open(dest, "wb") as out:
                out.write(z.read(n))
            copied += 1
    # Livre de quetes : un chapitre qui n'est plus dans le pack s'afficherait
    # sans nom. Il est entierement genere, donc rien d'autre n'y est perdu.
    quests = os.path.join(game, "config", "ftbquests", "quests")
    packed = {os.path.normpath(os.path.join(game, *n.split("/")[1:])) for n in z.namelist() if n.startswith("overrides/config/ftbquests/quests/")}
    if packed:
        for folder, _, files in os.walk(quests):
            for f in files:
                path = os.path.join(folder, f)
                if f.endswith(".snbt") and os.path.normpath(path) not in packed:
                    os.remove(path)
                    print("retire   quetes", os.path.relpath(path, quests))
print(f"\nTermine : {len(removed)} retires, {added} ajoutes, {copied} fichiers de config copies.")
