"""Compile les addons Tinkers' portés de la 1.20.1 (tools/ports-tinkers) vers mods/."""
from pathlib import Path
import json
import os
import shutil
import subprocess
import sys
import tempfile
import tomllib
import zipfile

from build_client_pack import ROOT, DIST
from build_correctif import bibliotheques

PORTS = ROOT / "tools/ports-tinkers"


def compiler(port, jars, temp):
    javac = Path(shutil.which("javap") or "javap").parent / ("javac.exe" if os.name == "nt" else "javac")
    classes = temp / ("classes-" + port.name)
    args = temp / f"{port.name}.args"
    chemins = os.pathsep.join(p.as_posix() for p in sorted(jars, reverse=True))
    sources = [p.as_posix() for p in sorted((port / "src").rglob("*.java"))]
    args.write_text("\n".join(f'"{p}"' for p in ["-classpath", chemins, *sources]), encoding="utf-8")
    subprocess.run([javac, "-encoding", "UTF-8", "--release", "21", "-proc:none", "-nowarn", "-Xmaxerrs", "400",
                    "-d", classes, "@" + str(args)], check=True)
    res = port / "res"
    for mixins in res.glob("*.mixins.json"):
        cfg = json.loads(mixins.read_text(encoding="utf-8"))
        for nom in cfg.get("client", []) + cfg.get("mixins", []):
            if not (classes / cfg["package"].replace(".", "/") / (nom + ".class")).is_file():
                raise FileNotFoundError(nom)
    mod = tomllib.loads((res / "META-INF/neoforge.mods.toml").read_text(encoding="utf-8"))["mods"][0]
    cible = ROOT / "mods" / f"{mod['modId']}-{mod['version']}.jar"
    archive = temp / cible.name
    with zipfile.ZipFile(archive, "w") as z:
        def ajouter(nom, contenu):
            z.writestr(zipfile.ZipInfo(nom), contenu, compress_type=zipfile.ZIP_DEFLATED)
        ajouter("META-INF/MANIFEST.MF", b"Manifest-Version: 1.0\r\n\r\n")
        ajouter("META-INF/LICENSE.txt", (port / "LICENSE").read_bytes())
        for dossier in (classes, res):
            for p in sorted(dossier.rglob("*")):
                if p.is_file():
                    ajouter(p.relative_to(dossier).as_posix(), p.read_bytes())
    archive.replace(cible)
    print(cible)


if __name__ == "__main__":
    DIST.mkdir(exist_ok=True)
    choix = sys.argv[1:] or [p.name for p in sorted(PORTS.iterdir()) if p.is_dir()]
    with tempfile.TemporaryDirectory(dir=DIST) as temp:
        libs = bibliotheques(Path(temp))
        echecs = 0
        for nom in choix:
            try:
                compiler(PORTS / nom, libs, Path(temp))
            except (subprocess.CalledProcessError, FileNotFoundError) as erreur:
                echecs += 1
                print(nom, "ÉCHEC :", type(erreur).__name__, erreur if isinstance(erreur, FileNotFoundError) else "")
    sys.exit(echecs)
