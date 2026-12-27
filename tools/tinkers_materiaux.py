"""Matériaux Tinkers' (Modern Foundry) tirés des métaux des autres mods du pack.

Écrit kubejs/data/mugsmp/tinkering, kubejs/data/mugsmp/recipe/tinkers et
kubejs/assets/mugsmp/tinkering, puis les noms dans les fichiers de langue.
Chaque recette est rangée dans palier_N : kubejs/server_scripts/mugsmp/paliers.js
retire les dossiers des paliers fermés.
"""
from pathlib import Path
import json
import shutil

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "kubejs/data/mugsmp"
ASSETS = ROOT / "kubejs/assets/mugsmp"
FER, DIAMANT, NETHERITE = "minecraft:iron", "minecraft:diamond", "minecraft:netherite"

# nom, nom français, nom anglais, ingrédient, palier du pack, niveau Tinkers,
# durabilité, dégâts, vitesse, couleur, trait des outils, trait des armures, apparence
MATERIAUX = [
    ("cast_iron", "Fonte", "Cast Iron", "#c:ingots/cast_iron", 1, 2, 420, 2.25, 5.0, "4A4A50", "heavy", "sturdy", "metal"),
    ("psimetal", "Psimétal", "Psimetal", "#c:ingots/psimetal", 1, 3, 700, 2.25, 7.0, "B9B6E8", "maintained", "magic_protection", "metal"),
    ("ruby", "Rubis", "Ruby", "#c:gems/ruby", 1, 2, 480, 2.5, 6.5, "D6213B", "scorching", "fire_protection", "crystal"),
    ("sapphire", "Saphir", "Sapphire", "#c:gems/sapphire", 1, 2, 560, 2.0, 7.0, "2C5BD8", "temperate", "frostshield", "crystal"),
    ("topaz", "Topaze", "Topaz", "#c:gems/topaz", 1, 2, 420, 2.0, 7.5, "F0A028", "experienced", "projectile_protection", "crystal"),

    ("mithril", "Mithril", "Mithril", "#c:ingots/mithril", 2, 3, 950, 2.5, 7.5, "9FD0D8", "lightweight", "magic_protection", "metal"),
    ("blaze_gold", "Or de blaze", "Blaze Gold", "#c:ingots/blaze_gold", 2, 3, 450, 2.25, 9.0, "F0A322", "searing", "fire_protection", "metal"),
    ("crimson_iron", "Fer cramoisi", "Crimson Iron", "#c:ingots/crimson_iron", 2, 3, 750, 2.75, 7.0, "D9546A", "jagged", "scorch_protection", "metal"),
    ("iesnium", "Iesnium", "Iesnium", "#c:ingots/iesnium", 2, 3, 850, 2.5, 8.0, "7FC4C9", "stoneshield", "warded", "metal"),
    ("carminite", "Carminite", "Carminite", "#c:gems/carminite", 2, 3, 650, 3.0, 6.0, "A81226", "necrotic", "restore", "crystal"),

    ("nethersteel", "Acier du Nether", "Nethersteel", "#c:ingots/nethersteel", 3, 4, 1500, 3.25, 7.0, "5A3640", "dense", "blast_protection", "metal"),
    ("pyrium", "Pyrium", "Pyrium", "#c:ingots/pyrium", 3, 4, 1200, 3.5, 7.0, "E0662A", "fiery", "tempered_protection", "metal"),
    ("ebony_psimetal", "Psimétal d'ébène", "Ebony Psimetal", "#c:ingots/ebony_psimetal", 3, 4, 1250, 3.75, 7.0, "2B2540", "insatiable", "kinetic", "metal"),
    ("ivory_psimetal", "Psimétal d'ivoire", "Ivory Psimetal", "#c:ingots/ivory_psimetal", 3, 4, 1250, 3.0, 9.0, "EFE9D4", "maintained", "consecrated", "metal"),
    ("cloggrum", "Cloggrum", "Cloggrum", "#c:ingots/cloggrum", 3, 3, 900, 2.75, 6.5, "8C7A5C", "ductile", "sturdy", "metal"),
    ("froststeel", "Acier de givre", "Froststeel", "#c:ingots/froststeel", 3, 3, 950, 2.75, 7.5, "A6CBE3", "freezing", "frostshield", "metal"),
    ("utherium", "Uthérium", "Utherium", "#c:gems/utherium", 3, 3, 1050, 3.0, 8.0, "D23B4E", "lacerating", "vital_protection", "crystal"),
    ("regalium", "Régalium", "Regalium", "#c:gems/regalium", 3, 3, 750, 2.5, 9.0, "F2C94A", "experienced", "golden", "crystal"),
    ("forgotten_metal", "Métal oublié", "Forgotten Metal", "#c:ingots/forgotten_metal", 3, 4, 1600, 3.5, 8.5, "4F9C8C", "valiant", "stalwart", "metal"),
    ("thallasium", "Thallasium", "Thallasium", "#c:ingots/thallasium", 3, 3, 800, 2.5, 7.0, "7FA6BF", "shock", "depth_protection", "metal"),
    ("terminite", "Terminite", "Terminite", "#c:ingots/terminite", 3, 3, 1100, 3.0, 8.0, "4FA58E", "enderference", "enderdodging", "metal"),
    ("aeternium", "Aeternium", "Aeternium", "#c:ingots/aeternium", 3, 4, 1750, 3.75, 8.5, "3C6B6B", "momentum", "recurrent_protection", "metal"),
    ("azure_silver", "Argent azur", "Azure Silver", "#c:ingots/azure_silver", 3, 3, 900, 2.5, 9.0, "8FA2F0", "lightweight", "consecrated", "metal"),
    ("crimson_steel", "Acier cramoisi", "Crimson Steel", "#c:ingots/crimson_steel", 3, 4, 1600, 3.75, 8.5, "C2183A", "conducting", "conductive", "metal"),
    ("azure_electrum", "Électrum azur", "Azure Electrum", "#c:ingots/azure_electrum", 3, 4, 1150, 3.25, 10.0, "5E86EE", "godspeed", "enderclearance", "metal"),

    ("tyrian_steel", "Acier tyrien", "Tyrian Steel", "#c:ingots/tyrian_steel", 4, 4, 2000, 4.0, 9.5, "A8248A", "ambush", "recurrent_protection", "metal"),
    ("zanite", "Zanite", "Zanite", "aether:zanite_gemstone", 4, 3, 1000, 3.0, 8.5, "8A3CE0", "stonebound", "stoneshield", "crystal"),
    ("gravitite", "Gravitite", "Gravitite", "aether:enchanted_gravitite", 4, 4, 1600, 3.75, 9.0, "D65BA6", "airborne", "skyfall", "crystal"),
    ("deepsilver", "Argent profond", "Deepsilver", "#c:ingots/deepsilver", 4, 3, 1300, 3.25, 8.0, "6C7A99", "solid", "stalwart", "metal"),
    ("golem_steel", "Acier de golem", "Golem Steel", "#c:ingots/golem_steel", 4, 4, 1900, 3.75, 8.5, "B98A5A", "kinetic", "ductile", "metal"),
    ("thermal_springstone", "Pierre thermale", "Thermal Springstone", "#c:ingots/thermal_springstone", 4, 4, 1450, 3.75, 8.0, "D9793F", "scorching", "tempered_protection", "metal"),
    ("amaramber", "Amarambre", "Amaramber", "#c:ingots/amaramber", 4, 3, 1100, 3.0, 8.5, "E3872D", "preserved", "restore", "metal"),
    ("aethersent", "Aethersent", "Aethersent", "#c:ingots/aethersent", 4, 4, 1500, 4.0, 9.0, "B58AF0", "ambush", "warded", "metal"),
    ("starlit_diamond", "Diamant stellaire", "Starlit Diamond", "#c:gems/starlit_diamond", 4, 4, 1900, 3.75, 10.0, "8FE3F5", "crystalstrike", "crystalstrike", "crystal"),
    ("unrealium", "Unréalium", "Unrealium", "#c:ingots/unrealium", 4, 4, 1800, 4.0, 9.5, "6E4BD8", "insatiable", "enderclearance", "metal"),
]

ARMURE = {2: (2, 5, 4, 2, 0.0), 3: (2, 7, 5, 2, 1.0), 4: (3, 8, 6, 3, 2.0)}  # bottes, torse, jambes, casque, robustesse


def ecrire(chemin, contenu):
    chemin.parent.mkdir(parents=True, exist_ok=True)
    chemin.write_text(json.dumps(contenu, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


def stats(niveau, duree, degats, vitesse):
    # Une tête lourde donne un manche lent, une tête rapide un manche léger.
    poids = round((degats - 2.0) * 0.05, 2)
    elan = round((vitesse - 7.0) * 0.03, 2)
    bottes, torse, jambes, casque, robuste = ARMURE[niveau]
    base = duree ** 0.5 * 14
    plaque = {"toughness": robuste} if robuste else {}
    f = "modernfoundry:"
    return {
        f + "head": {"durability": duree, "melee_attack": degats, "mining_speed": vitesse,
                     "mining_tier": {2: FER, 3: DIAMANT, 4: NETHERITE}[niveau]},
        f + "handle": {"durability": round((duree - 800) / 8000, 2), "melee_damage": poids,
                       "melee_speed": round(elan - poids / 2, 2), "mining_speed": elan},
        f + "binding": {},
        f + "grip": {"accuracy": round(-elan / 2, 2), "durability": round((duree - 800) / 8000, 2), "melee_damage": degats},
        f + "limb": {"accuracy": 0.0, "draw_speed": round(elan - poids, 2), "durability": duree, "velocity": poids},
        f + "maille": {},
        f + "plating_boots": {"armor": bottes, "durability": round(base * 0.81), **plaque},
        f + "plating_chestplate": {"armor": torse, "durability": round(base), **plaque},
        f + "plating_leggings": {"armor": jambes, "durability": round(base * 0.94), **plaque},
        f + "plating_helmet": {"armor": casque, "durability": round(base * 0.69), **plaque},
        f + "plating_shield": {"durability": round(base * 1.13), **plaque},
    }


def main():
    for dossier in (DATA / "tinkering", DATA / "recipe/tinkers", ASSETS / "tinkering"):
        if dossier.exists():
            shutil.rmtree(dossier)
    noms = {"fr_fr": {}, "en_us": {}}
    for nom, fr, en, source, palier, niveau, duree, degats, vitesse, couleur, outil, armure, allure in MATERIAUX:
        if source.startswith("#"):
            ingredient = {"tag": source[1:]}
            condition = {"type": "hilt:tag_filled", "tag": source[1:]}
        else:
            ingredient = {"item": source}
            condition = {"type": "neoforge:item_exists", "item": source}
        base = DATA / "tinkering/materials"
        ecrire(base / "definition" / f"{nom}.json",
               {"condition": condition, "craftable": True, "hidden": False, "sortOrder": 50 + palier, "tier": niveau})
        ecrire(base / "stats" / f"{nom}.json", {"stats": stats(niveau, duree, degats, vitesse)})
        ecrire(base / "traits" / f"{nom}.json", {
            "default": [{"level": 1, "name": f"modernfoundry:{outil}"}],
            "perStat": {"modernfoundry:armor": [{"level": 1, "name": f"modernfoundry:{armure}"}]}})
        ecrire(DATA / f"recipe/tinkers/palier_{palier}/{nom}.json", {
            "type": "modernfoundry:material", "id": f"mugsmp:tinkers/palier_{palier}/{nom}",
            "neoforge:conditions": [condition],
            "ingredient": ingredient, "material": f"mugsmp:{nom}", "needed": 1, "value": 1})
        ecrire(ASSETS / "tinkering/materials" / f"{nom}.json", {
            "color": "FF" + couleur, "fallbacks": ["crystal", "rock"] if allure == "crystal" else ["metal"]})
        noms["fr_fr"][f"material.mugsmp.{nom}"] = fr
        noms["en_us"][f"material.mugsmp.{nom}"] = en
    # Jamais tirés au sort sur l'équipement trouvé dans les coffres.
    ecrire(ROOT / "kubejs/data/modernfoundry/tinkering/tags/materials/exclude_from_loot.json",
           {"values": [{"id": f"mugsmp:{m[0]}", "required": False} for m in MATERIAUX]})
    for langue, ajouts in noms.items():
        fichier = ASSETS / f"lang/{langue}.json"
        texte = fichier.read_bytes().decode("utf-8")
        ancien = {k: v for k, v in json.loads(texte).items() if not k.startswith("material.mugsmp.")}
        fin = "\r\n" if "\r\n" in texte else "\n"
        sortie = json.dumps({**ancien, **ajouts}, ensure_ascii=False, indent=2) + "\n"
        fichier.write_bytes(sortie.replace("\n", fin).encode("utf-8"))
    print(len(MATERIAUX), "matériaux écrits")


if __name__ == "__main__":
    main()
