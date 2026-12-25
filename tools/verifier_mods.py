"""Verifie, sans lancer le jeu, qu'aucun mod n'en casse un autre.

Lit le code de tous les mods et cherche :
  - un appel vers une fonction ou une classe qui n'existe plus chez un autre mod
  - une modification (mixin) d'un autre mod dont la cible a disparu
Ces erreurs ne se voient en jeu que le jour ou l'on touche la chose concernee.

Les cas deja examines sont dans verifier_mods_connus.txt. Tout nouveau cas arrete la publication.

Usage :  python tools/verifier_mods.py [--accepter] [--instance NOM]
  --accepter   ajoute les nouveaux cas a la liste, une fois examines
"""
import argparse, hashlib, io, json, os, re, struct, sys, tomllib, zipfile
from collections import defaultdict
from multiprocessing import Pool
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONNUS = Path(__file__).with_name("verifier_mods_connus.txt")
PRISM = Path(os.environ.get("APPDATA", "")) / "PrismLauncher"
MIXIN = "Lorg/spongepowered/asm/mixin/"
JEU = ("net/minecraft/", "com/mojang/", "net/neoforged/")
JAVA = ("java/", "javax/")
# Bibliotheques fournies avec le jeu : des mods n'en embarquent qu'un morceau.
FOURNIES = ("org/apache/", "com/google/", "io/netty/", "it/unimi/", "org/joml/", "org/lwjgl/", "org/slf4j/", "org/objectweb/",
            "org/spongepowered/", "com/llamalad7/", "com/electronwill/", "com/sun/", "com/ibm/", "net/jodah/", "org/jline/",
            "cpw/mods/", "net/minecrell/", "org/antlr/", "org/openjdk/")
# Presents sur tout objet, meme quand le code vise une interface.
OBJET = {"getClass", "hashCode", "equals", "toString", "notify", "notifyAll", "wait", "clone", "finalize"}


def annotations(b, i, u):
    """Lit un attribut d'annotations : [(type, {nom: valeur})]."""
    def valeur(i):
        t = chr(b[i]); i += 1
        if t == "e":
            return u(struct.unpack_from(">H", b, i + 2)[0]), i + 4
        if t == "@":
            return annotation(i)
        if t == "[":
            n, i, liste = struct.unpack_from(">H", b, i)[0], i + 2, []
            for _ in range(n):
                v, i = valeur(i)
                liste.append(v)
            return liste, i
        return u(struct.unpack_from(">H", b, i)[0]), i + 2

    def annotation(i):
        t, n = struct.unpack_from(">HH", b, i)
        i, d = i + 4, {}
        for _ in range(n):
            nom = u(struct.unpack_from(">H", b, i)[0])
            d[nom], i = valeur(i + 2)
        return (u(t), d), i

    n, i, liste = struct.unpack_from(">H", b, i)[0], i + 2, []
    for _ in range(n):
        a, i = annotation(i)
        liste.append(a)
    return liste


def lire_classe(b):
    """(nom, parent, interfaces, membres, appels, mixin) ; mixin = (annotations de classe, celles des methodes)."""
    n, i, c, k = struct.unpack_from(">H", b, 8)[0], 10, None, 1
    c = [None] * n
    while k < n:
        t = b[i]; i += 1
        if t == 1:
            l = struct.unpack_from(">H", b, i)[0]
            c[k] = b[i + 2:i + 2 + l]; i += 2 + l
        elif t in (7, 8, 16, 19, 20):
            c[k] = (t, struct.unpack_from(">H", b, i)[0]); i += 2
        elif t in (9, 10, 11, 12, 17, 18):
            c[k] = (t, *struct.unpack_from(">HH", b, i)); i += 4
        elif t in (3, 4):
            c[k] = struct.unpack_from(">i", b, i)[0]; i += 4
        elif t in (5, 6):
            i += 8; k += 1
        elif t == 15:
            i += 3
        k += 1

    def u(x):
        v = c[x]
        return v.decode("utf-8", "replace") if isinstance(v, bytes) else v

    def classe(x):
        return u(c[x][1])

    greffe = b"Lorg/spongepowered/asm/mixin/Mixin;" in b
    _, moi, parent, ni = struct.unpack_from(">HHHH", b, i)
    interfaces = [classe(x) for x in struct.unpack_from(f">{ni}H", b, i + 8)]
    i += 8 + 2 * ni

    def attributs(i):
        nb, i, notes = struct.unpack_from(">H", b, i)[0], i + 2, []
        for _ in range(nb):
            nom, taille = struct.unpack_from(">HI", b, i)
            if greffe and c[nom] in (b"RuntimeVisibleAnnotations", b"RuntimeInvisibleAnnotations"):
                notes += annotations(b, i + 6, u)
            i += 6 + taille
        return notes, i

    membres, notees = set(), []
    for _ in range(2):
        nb = struct.unpack_from(">H", b, i)[0]; i += 2
        for _ in range(nb):
            _, nom, desc = struct.unpack_from(">HHH", b, i)
            membres.add((u(nom), u(desc)))
            notes, i = attributs(i + 6)
            if notes:
                notees.append((u(nom), u(desc), notes))
    appels = set()
    for x in c:
        if type(x) is tuple and x[0] in (9, 10, 11):
            cible, nt = classe(x[1]), c[x[2]]
            if cible[0] != "[" and not cible.startswith(JAVA):
                appels.add((cible, u(nt[1]), u(nt[2])))
    mixin = (attributs(i)[0], notees) if greffe else None
    return classe(moi), classe(parent) if parent else None, interfaces, membres, appels, mixin


def lire_json(texte):
    texte = re.sub(r"(?m)^\s*//.*$", "", texte)
    return json.loads(re.sub(r",(\s*[\]}])", r"\1", texte))


def lire_jar(chemin):
    sortie = []

    def ouvrir(source, nom, niveau):
        z = zipfile.ZipFile(source)
        classes, configs, textes = [], [], ""
        for n in z.namelist():
            if n.endswith(".class") and not n.startswith("META-INF/") and not n.endswith("-info.class"):
                try:
                    classes.append(lire_classe(z.read(n)))
                except (struct.error, IndexError, TypeError):
                    pass  # classe volontairement illisible (code brouille)
            elif n.endswith(".jar") and niveau < 3:
                try:
                    ouvrir(io.BytesIO(z.read(n)), f"{nom} > {n.rsplit('/', 1)[-1]}", niveau + 1)
                except zipfile.BadZipFile:
                    pass
            elif n in ("META-INF/neoforge.mods.toml", "META-INF/MANIFEST.MF"):
                textes += z.read(n).decode("utf-8", "replace").replace("\r\n ", "")
            elif n.endswith(".json") and "mixin" in n and not n.startswith(("assets/", "data/")):
                configs.append(n)
        lus = []
        for n in configs:
            if n in textes:
                try:
                    lus.append(lire_json(z.read(n).decode("utf-8-sig")))
                except ValueError:
                    print(f"  reglage illisible, ignore : {nom} {n}")
        sortie.append((nom, niveau, classes, lus))

    ouvrir(chemin, Path(chemin).name, 0)
    return sortie


def version(texte):
    return [int(x) for x in re.findall(r"\d+", texte)]


def fichiers_du_jeu():
    pack = tomllib.loads((ROOT / "pack.toml").read_text(encoding="utf-8"))["versions"]
    lib = PRISM / "libraries/net"
    neo = lib / "neoforged/neoforge" / pack["neoforge"]
    jeu = sorted(lib.glob(f"minecraft/client/{pack['minecraft']}-*/*srg.jar"))[-1:]
    neoforge = [*neo.glob("*-client.jar"), *neo.glob("*-universal.jar")]
    if not jeu or len(neoforge) < 2:
        sys.exit(f"NeoForge {pack['neoforge']} introuvable : lance une fois l'instance dans Prism, puis recommence.")
    autres = defaultdict(list)
    for p in lib.glob("neoforged/**/*.jar"):
        if "neoforged/neoforge/" not in p.as_posix() and "installer" not in p.name:
            autres[p.parent.parent].append(p)
    return neoforge + jeu + [max(v, key=lambda p: version(p.parent.name)) for v in autres.values()]


def fichiers_des_mods(instance):
    """Les mods exacts du depot, pris dans Prism ou dans dist/server-cache."""
    dossiers = (PRISM / "instances" / instance / "minecraft/mods", ROOT / "dist/server-cache")
    mods, manque = sorted((ROOT / "mods").glob("*.jar")), []
    for fiche in sorted((ROOT / "mods").glob("*.pw.toml")):
        meta = tomllib.loads(fiche.read_text(encoding="utf-8"))
        nom, dl = meta["filename"], meta["download"]
        for p in (d / nom for d in dossiers):
            if p.is_file() and hashlib.new(dl["hash-format"], p.read_bytes()).hexdigest() == dl["hash"]:
                mods.append(p)
                break
        else:
            manque.append(nom)
    if manque:
        sys.exit("Mods a telecharger d'abord : " + ", ".join(manque))
    return mods


def liste(v):
    return v if isinstance(v, list) else [] if v is None else [v]


def analyser(jeu, mods):
    """Renvoie {cas: mod concerne}."""
    chemins = sorted({str(p) for p in [*jeu, *mods]}, key=lambda p: -os.path.getsize(p))
    with Pool(min(8, os.cpu_count() or 2)) as pool:
        lus = [x for r in pool.imap_unordered(lire_jar, chemins) for x in r]
    noms_jeu = [p.name for p in jeu]
    # A nom egal, une classe vient du jeu, puis du mod lui-meme, puis de la copie embarquee la plus recente.
    lus.sort(key=lambda x: (noms_jeu.index(x[0]) - 99 if x[0] in noms_jeu else x[1],
                            [-v for v in version(x[0].rsplit(" > ", 1)[-1])], x[0]))
    C, origine, configs = {}, {}, []
    for nom, _, classes, reglages in lus:
        configs += [(nom, r) for r in reglages]
        for c in classes:
            if c[0] not in C:
                C[c[0]], origine[c[0]] = c, nom

    # Ce que les mixins ajoutent a leurs cibles.
    cibles, ajouts, contrats = {}, defaultdict(set), defaultdict(list)
    for nom, c in C.items():
        if c[5]:
            for t, v in c[5][0]:
                if t == MIXIN + "Mixin;":
                    cibles[nom] = {x[1:-1] for x in liste(v.get("value"))} | {x.replace(".", "/") for x in liste(v.get("targets"))}
                    for cible in cibles[nom]:
                        ajouts[cible] |= c[3]
                        contrats[cible] += c[2]
                    contrats[nom] += cibles[nom]

    memoire = {}

    def herite(c):
        """(membres, complet) ; complet est None si un parent vient de Java, False s'il est inconnu."""
        if c in memoire:
            return memoire[c]
        memoire[c] = (set(), True)
        if c not in C:
            r = set(), True if c == "java/lang/Object" else None if c.startswith(JAVA) else False
        else:
            membres, complet = C[c][3] | ajouts[c], True
            for parent in [C[c][1] or "java/lang/Object", *C[c][2], *contrats[c]]:
                m, ok = herite(parent)
                membres |= m
                complet = False if False in (complet, ok) else None if None in (complet, ok) else True
            r = membres, complet
        memoire[c] = r
        return r

    paquets = {"/".join(c.split("/")[:3]) for c in C}
    cas = {}
    for nom, c in C.items():
        if origine[nom] in noms_jeu:
            continue
        for cible, m, d in c[4]:
            if cible not in C:
                if not cible.startswith(FOURNIES) and "/".join(cible.split("/")[:3]) in paquets:
                    cas[f"classe absente | {nom} -> {cible}"] = origine[nom]
            elif m == "<init>":
                if (m, d) not in C[cible][3]:
                    cas[f"appel absent | {nom} -> {cible}.{m}{d}"] = origine[nom]
            elif m not in OBJET:
                membres, complet = herite(cible)
                if (m, d) in membres or complet is False or complet is None and not re.search(r"L(?!java)", d):
                    continue
                cas[f"appel absent | {nom} -> {cible}.{m}{d}"] = origine[nom]

    # Les modifications d'un mod par un autre.
    for jar, r in configs:
        if not r.get("package"):
            continue
        defaut = (r.get("injectors") or {}).get("defaultRequire", 0)
        for x in {x for cle in ("mixins", "client", "server") for x in r.get(cle) or [] if x}:
            nom = f"{r['package']}.{x}".replace(".", "/")
            for cible in cibles.get(nom, ()):
                if cible.startswith(JEU) or cible not in C:
                    continue
                for h, hd, notes in C[nom][5][1]:
                    for t, v in notes:
                        ou = f"modification sans cible | {nom}.{h} -> {cible}"
                        if t == MIXIN + "Overwrite;" or t == MIXIN + "Shadow;" and not h.startswith("shadow$"):
                            if "aliases" not in v and (h, hd) not in herite(cible)[0] - C[nom][3] and (h, hd) not in C[cible][3]:
                                cas[f"{ou}.{h}{hd}"] = jar
                        elif "method" in v and v.get("require", defaut) not in (0, -1):
                            if manque := viser(v, C[cible]):
                                cas[f"{ou} : {manque}"] = jar
    return cas


def decouper(ref):
    """'Lproprio;nom(desc)' -> (proprio, nom, desc), None quand ce n'est pas precise."""
    ref = re.sub(r"\s", "", ref)
    m = re.match(r"(?:L([^;(:]+);)?([^(:]*)(?::?(.*))?$", ref)
    return m[1], m[2], m[3] or None


def viser(v, cible):
    for ref in liste(v["method"]):
        if not isinstance(ref, str) or ref.startswith("@"):
            return None
        _, nom, desc = decouper(ref)
        nom = re.sub(r"\{.*", "", nom)
        large = nom[-1:] in ("*", "+")
        nom = nom[:-1] if large else nom
        if any((n == nom or large and not nom) and desc in (None, d) for n, d in cible[3]):
            break
    else:
        return "fonction " + ", ".join(liste(v["method"]))
    vises = []
    for _, at in liste(v.get("at")):
        genre = at.get("value", "")
        if "target" not in at or not (genre.startswith("INVOKE") or genre == "FIELD"):
            return None
        vises.append(at["target"])
    for ref in vises:
        p, nom, desc = decouper(ref)
        if any(n == nom and p in (None, q) and desc in (None, d) for q, n, d in cible[4]) or p and p.startswith(JAVA):
            return None
    return "appel " + ", ".join(vises) if vises else None


def main():
    options = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    options.add_argument("--accepter", action="store_true")
    options.add_argument("--instance", default="MugSMP-S3-test")
    o = options.parse_args()
    mods = fichiers_des_mods(o.instance)
    cas = analyser(fichiers_du_jeu(), mods)
    connus = set(CONNUS.read_text(encoding="utf-8").splitlines()) if CONNUS.is_file() else set()
    nouveaux = sorted(set(cas) - connus)
    if o.accepter:
        CONNUS.write_text("\n".join(sorted(cas)) + "\n", encoding="utf-8", newline="\n")
        print(f"{len(cas)} cas dans la liste, dont {len(nouveaux)} nouveaux.")
        return
    par_mod = defaultdict(list)
    for x in nouveaux:
        par_mod[cas[x]].append(x)
    for mod, l in sorted(par_mod.items()):
        print(f"{mod} : {len(l)} nouveau(x) cas")
        for x in l[:5]:
            print("   " + x[:300])
    if nouveaux:
        sys.exit(f"{len(nouveaux)} nouveau(x) cas dans {len(par_mod)} mod(s) : une mise a jour a peut-etre casse un mod.\n"
                 "A examiner avant de publier. Si c'est sans danger : python tools/verifier_mods.py --accepter")
    print(f"{len(mods)} mods verifies, aucun nouveau probleme entre eux")


if __name__ == "__main__":
    main()
