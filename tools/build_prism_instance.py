"""Écrit dist/MugSMP-S3-Prism.zip : l'instance Prism à donner aux joueurs.

Elle ne contient aucun mod. Avant chaque lancement, packwiz-installer lit pack.toml
sur GitHub, branche main, et télécharge seulement ce qui a changé.

Usage :  python tools/build_prism_instance.py
"""
import hashlib, json, tomllib, urllib.request, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PACK_URL = "https://raw.githubusercontent.com/Sadmug/mugsmp/main/pack.toml"
JAR = "packwiz-installer-bootstrap.jar"
JAR_URL = "https://github.com/packwiz/packwiz-installer-bootstrap/releases/download/v0.0.3/" + JAR
JAR_SHA256 = "a8fbb24dc604278e97f4688e82d3d91a318b98efc08d5dbfcbcbcab6443d116c"
MEMOIRE = 7168  # Mo, réglage README pour un PC de 16 Go

versions = tomllib.loads((ROOT / "pack.toml").read_text(encoding="utf-8"))["versions"]
with urllib.request.urlopen(JAR_URL, timeout=60) as r:
    jar = r.read()
if hashlib.sha256(jar).hexdigest() != JAR_SHA256:
    raise SystemExit("Empreinte incorrecte : " + JAR)

config = f"""[General]
ConfigVersion=1.3
InstanceType=OneSix
name=MugSMP Saison 3
iconKey=mugsmp
OverrideCommands=true
PreLaunchCommand="\\"$INST_JAVA\\" -jar {JAR} {PACK_URL}"
OverrideMemory=true
MinMemAlloc=2048
MaxMemAlloc={MEMOIRE}
"""
composants = {"formatVersion": 1, "components": [
    {"uid": "net.minecraft", "version": versions["minecraft"], "important": True},
    {"uid": "net.neoforged", "version": versions["neoforge"]}]}

sortie = ROOT / "dist" / "MugSMP-S3-Prism.zip"
sortie.parent.mkdir(exist_ok=True)
with zipfile.ZipFile(sortie, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("instance.cfg", config)
    z.writestr("mmc-pack.json", json.dumps(composants, indent=4))
    z.write(ROOT / "icon.png", "mugsmp.png")
    z.writestr("minecraft/" + JAR, jar)
print(sortie, sortie.stat().st_size // 1024, "Ko")
