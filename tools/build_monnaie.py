"""Renomme la monnaie du pack en dinars, à l'affichage seulement.

Lit les textes de Create: Numismatics et de Numismatics Treasury dans les jars
donnés et écrit les lignes changées dans kubejs/assets/. Les identifiants des
objets (numismatics:spur, etc.) ne changent pas.

Usage :  python tools/build_monnaie.py numismatics.jar treasury.jar
"""
import json, os, re, sys, zipfile

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VALEURS = {"spur": 1, "bevel": 8, "sprocket": 16, "cog": 64, "crown": 512, "sun": 4096}


def fixes(langue):
    """Textes de Numismatics réécrits : les pièces portent leur valeur."""
    fr = langue == "fr_fr"
    sortie = {}
    for nom, valeur in VALEURS.items():
        s = "s" if valeur > 1 else ""
        nombre = f"{valeur:,}".replace(",", " " if fr else ",")
        sortie["item.numismatics." + nom] = f"Pièce de {nombre} dinar{s}" if fr else f"{nombre} Dinar Coin"
        sortie["item.numismatics.%s.plural" % nom] = f"pièces de {nombre} dinar{s}" if fr else f"{nombre} Dinar Coins"
    if not fr:
        sortie["numismatics.ponder.vendor_intro.text_1"] = "This vendor is selling 8 apples for 72 dinars."
        sortie["numismatics.ponder.vendor_intro.text_3"] = "This vendor is buying 16 oak logs for 8 dinars."
    return sortie


def convertir(jar, espace):
    with zipfile.ZipFile(jar) as z:
        for langue in ("en_us", "fr_fr"):
            source = json.loads(z.read(f"assets/{espace}/lang/{langue}.json").decode("utf-8-sig"))
            change = {}
            for cle, texte in source.items():
                neuf = texte.replace("%s¤", "%s dinars").replace("¤", "dinars")
                neuf = re.sub(r"\bspur(s?)\b", r"dinar\1", neuf)
                if neuf != texte:
                    change[cle] = neuf
            if espace == "numismatics":
                change.update({c: t for c, t in fixes(langue).items() if c in source})
            chemin = os.path.join(REPO, "kubejs", "assets", espace, "lang", langue + ".json")
            os.makedirs(os.path.dirname(chemin), exist_ok=True)
            with open(chemin, "w", encoding="utf-8", newline="\n") as f:
                json.dump(change, f, ensure_ascii=False, indent=1)
                f.write("\n")
            print(espace, langue, len(change), "textes")


convertir(sys.argv[1], "numismatics")
convertir(sys.argv[2], "numismatics_treasury")
