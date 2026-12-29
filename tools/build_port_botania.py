"""Compile les addons Botania adaptés à Botania Revived (tools/ports-botania) vers mods/.

--sortie DOSSIER : écrire ailleurs que dans mods/
--bibliotheques DOSSIER : jars en plus de ceux de l'instance (AE2 tant qu'il n'y est pas installé)
"""
from pathlib import Path
import argparse
import json
import os
import shutil
import subprocess
import sys
import tempfile
import tomllib
import zipfile

from build_client_pack import ROOT
from build_correctif import bibliotheques

PORTS = ROOT / "tools/ports-botania"


def compiler(port, jars, temp, sortie):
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
    cible = sortie / f"{mod['modId']}-{mod['version']}.jar"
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
    # shutil.move : la sortie peut être sur un autre disque que le dossier temporaire
    cible.unlink(missing_ok=True)
    shutil.move(archive, cible)
    print(cible)


if __name__ == "__main__":
    options = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    options.add_argument("ports", nargs="*", help="dossiers de tools/ports-botania (tous par défaut)")
    options.add_argument("--sortie", type=Path, default=ROOT / "mods")
    options.add_argument("--bibliotheques", type=Path)
    options = options.parse_args()
    choix = options.ports or [p.name for p in sorted(PORTS.iterdir()) if p.is_dir()]
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as temp:
        libs = bibliotheques(Path(temp))
        if options.bibliotheques:
            libs.update(options.bibliotheques.glob("*.jar"))
        echecs = 0
        for nom in choix:
            try:
                compiler(PORTS / nom, libs, Path(temp), options.sortie)
            except (subprocess.CalledProcessError, FileNotFoundError) as erreur:
                echecs += 1
                print(nom, "ÉCHEC :", type(erreur).__name__, erreur if isinstance(erreur, FileNotFoundError) else "")
    sys.exit(echecs)
