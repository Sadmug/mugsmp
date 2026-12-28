"""Compile le correctif MugSMP avec un JDK 21+ et les bibliothèques de Prism."""
from pathlib import Path
import json
import os
import shutil
import subprocess
import tempfile
import tomllib
import zipfile

from build_client_pack import ROOT, DIST, instance

PROJECT = ROOT / "tools/correctif-equipes"
RES = PROJECT / "res"
LIBS = Path(os.environ["APPDATA"]) / "PrismLauncher/libraries"
# Se limiter aux bibliothèques du client 1.21.1 (authlib 7, par exemple,
# retire GameProfile.getId() dont FTB Teams a besoin).
PREFIXES = (
    "lwjgl-3.3.3.jar", "lwjgl-glfw-3.3.3.jar",
    "neoforge-21.1.268-client", "neoforge-21.1.268-universal", "loader-4.0.45",
    "client-1.21.1-20240808.144430-srg", "sponge-mixin-0.16", "gson-2.10.1",
    "guava-", "bus-8", "slf4j-api", "log4j-api", "brigadier-", "datafixerupper-8",
    "authlib-6.0", "mergetool-2", "joml", "fastutil", "annotations-", "core-3.",
    "asm-9", "asm-tree-9", "commons-lang3", "jsr305-", "logging-1.2.7", "netty-buffer-4.1.97",
    "netty-common-4.1.97",
)


def bibliotheques(temp):
    """Mods de l'instance, bibliothèques de Prism et jars embarqués utiles à la compilation."""
    mods = instance("MugSMP-S3-test") / "mods"
    jars = {p for p in mods.glob("*.jar") if not p.name.startswith("mugsmp-correctif-")}
    # Un mod ajouté au pack mais pas encore copié dans l'instance.
    presents = {p.name for p in jars}
    for fiche in (ROOT / "mods").glob("*.pw.toml"):
        nom = tomllib.loads(fiche.read_text(encoding="utf-8"))["filename"]
        cache = DIST / "server-cache" / nom
        if nom not in presents and cache.is_file():
            jars.add(cache)
    jars.update(p for p in LIBS.rglob("*.jar") if p.name.startswith(PREFIXES))
    for src in sorted(jars):
        with zipfile.ZipFile(src) as z:
            for name in z.namelist():
                if name.startswith(("META-INF/jarjar/", "META-INF/jars/")) and name.endswith(".jar"):
                    embedded = temp / Path(name).name
                    if embedded.name.lower().startswith(("accessories-", "hilt-", "tiny-config-", "mixinextras-", "flywheel-",
                                                        "ponder-", "registrate-", "net.caffeinemc.sodium-")):
                        embedded.write_bytes(z.read(name))
                        jars.add(embedded)
    return jars


def compile_jar(temp):
    jars = bibliotheques(temp)
    jdk = Path(shutil.which("javap") or "javap").parent
    javac = jdk / ("javac.exe" if os.name == "nt" else "javac")
    classes = temp / "classes"
    args = temp / "javac.args"
    classpath = os.pathsep.join(p.as_posix() for p in sorted(jars, reverse=True))
    sources = [p.as_posix() for p in sorted((PROJECT / "src").rglob("*.java"))]
    args.write_text("\n".join(f'"{p}"' for p in ["-classpath", classpath, *sources]), encoding="utf-8")
    subprocess.run([javac, "-encoding", "UTF-8", "--release", "21", "-proc:none",
                    "-d", classes, "@" + str(args)], check=True)
    for mixins in RES.glob("*.mixins.json"):
        cfg = json.loads(mixins.read_text(encoding="utf-8"))
        for name in cfg.get("client", []) + cfg.get("mixins", []):
            path = classes / cfg["package"].replace(".", "/") / (name + ".class")
            if not path.is_file():
                raise FileNotFoundError(path)

    version = tomllib.loads((RES / "META-INF/neoforge.mods.toml").read_text(encoding="utf-8"))["mods"][0]["version"]
    target = ROOT / "mods" / f"mugsmp-correctif-{version}.jar"
    archive = temp / target.name
    with zipfile.ZipFile(archive, "w") as z:
        def add(name, data):
            z.writestr(zipfile.ZipInfo(name), data, compress_type=zipfile.ZIP_DEFLATED)
        add("META-INF/MANIFEST.MF", b"Manifest-Version: 1.0\r\n\r\n")
        for folder in (classes, RES):
            for p in sorted(folder.rglob("*")):
                if p.is_file():
                    add(p.relative_to(folder).as_posix(), p.read_bytes())
    archive.replace(target)
    print(target)


if __name__ == "__main__":
    DIST.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=DIST) as temp:
        compile_jar(Path(temp))
