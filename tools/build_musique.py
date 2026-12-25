"""Compile MugSMP Musique (disques SoundCloud et liens YouTube pour Etched)."""
from pathlib import Path
import os
import shutil
import subprocess
import tempfile
import tomllib
import zipfile

from build_client_pack import ROOT, DIST, instance
from build_correctif import LIBS, PREFIXES

PROJECT = ROOT / "tools/musique"


def main():
    DIST.mkdir(exist_ok=True)
    decodeur = PROJECT / "lib/decodeur-aac.jar"
    jars = [decodeur, *(instance("MugSMP-S3-test") / "mods").glob("etched-*.jar"),
            *(p for p in LIBS.rglob("*.jar") if p.name.startswith(PREFIXES))]
    jdk = Path(shutil.which("javap") or "javap").parent
    with tempfile.TemporaryDirectory(dir=DIST) as t:
        temp = Path(t)
        classes, args = temp / "classes", temp / "javac.args"
        sources = sorted((PROJECT / "src").rglob("*.java"))
        args.write_text("\n".join(f'"{p}"' for p in ["-classpath", os.pathsep.join(p.as_posix() for p in jars),
                                                    *(p.as_posix() for p in sources)]), encoding="utf-8")
        subprocess.run([jdk / ("javac.exe" if os.name == "nt" else "javac"), "-encoding", "UTF-8", "--release", "21",
                        "-proc:none", "-d", classes, "@" + str(args)], check=True)
        version = tomllib.loads((PROJECT / "res/META-INF/neoforge.mods.toml").read_text(encoding="utf-8"))["mods"][0]["version"]
        target = ROOT / "mods" / f"mugsmp-musique-{version}.jar"
        archive = temp / target.name
        with zipfile.ZipFile(archive, "w") as z:
            def add(name, data):
                z.writestr(zipfile.ZipInfo(name), data, compress_type=zipfile.ZIP_DEFLATED)
            add("META-INF/MANIFEST.MF", b"Manifest-Version: 1.0\r\n\r\n")
            for folder in (classes, PROJECT / "res"):
                for p in sorted(folder.rglob("*")):
                    if p.is_file():
                        add(p.relative_to(folder).as_posix(), p.read_bytes())
            with zipfile.ZipFile(decodeur) as d:
                for name in d.namelist():
                    add(name, d.read(name))
        archive.replace(target)
        print(target, target.stat().st_size // 1024, "Ko")


if __name__ == "__main__":
    main()
