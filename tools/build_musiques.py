"""Met dans le pack les musiques jouées à l'ouverture des paliers.

Déposer les fichiers audio dans dist/musiques/ (tout format lu par ffmpeg). Ils
sont reconnus par leur titre d'origine ou par le nom interlude_2, 3 ou 4 :
    palier 2 : Silence before the storms
    palier 3 : Storms before the catastrophes
    palier 4 : Catastrophes before the calamity

Le script écrit kubejs/assets/mugsmp/sounds.json et sounds/. Ces musiques de
DM DOKURO sont sous droits réservés : ne les pousser que sur un dépôt privé.

Usage :  python tools/build_musiques.py
"""
import json, os, re, subprocess, sys

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SOURCE = os.path.join(REPO, "dist", "musiques")
SORTIE = os.path.join(REPO, "kubejs", "assets", "mugsmp")
TITRES = {2: "silence before", 3: "storms before", 4: "catastrophes before"}

os.makedirs(SOURCE, exist_ok=True)
trouves = {}
for fichier in sorted(os.listdir(SOURCE)):
    simple = re.sub(r"[^a-z0-9]+", " ", fichier.lower())
    for palier, titre in TITRES.items():
        if titre in simple or simple.startswith("interlude %d " % palier):
            trouves[palier] = os.path.join(SOURCE, fichier)
manquants = [TITRES[p] + "..." for p in TITRES if p not in trouves]
if manquants:
    sys.exit("Il manque dans %s : %s" % (SOURCE, ", ".join(manquants)))

os.makedirs(os.path.join(SORTIE, "sounds"), exist_ok=True)
sons = {}
for palier, chemin in sorted(trouves.items()):
    nom = "interlude_%d" % palier
    ogg = os.path.join(SORTIE, "sounds", nom + ".ogg")
    fait = subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", chemin, "-vn", "-map_metadata", "-1",
                           "-c:a", "libvorbis", "-q:a", "4", "-ar", "44100", "-ac", "2", ogg])
    if fait.returncode:
        sys.exit("ffmpeg n'a pas pu lire " + chemin)
    sons[nom] = {"category": "record", "sounds": [{"name": "mugsmp:" + nom, "stream": True}]}
    print("palier", palier, ":", os.path.basename(chemin), "->", os.path.getsize(ogg) // 1024, "Ko")
with open(os.path.join(SORTIE, "sounds.json"), "w", encoding="utf-8", newline="\n") as f:
    json.dump(sons, f, indent=1)
    f.write("\n")
