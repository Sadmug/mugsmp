"""Écrit les cinq arbres de compétences de MugSMP dans config/puffish_skills/.

Les classes et les armes ont déjà leurs arbres (mod Skill Tree de la RPG
Series). Ceux-ci couvrent les autres voies. Ils ne donnent que des bonus :
aucune compétence ne débloque de contenu.

Chaque arbre : une racine, trois branches de quatre compétences, un sommet.
Tout le monde peut finir un arbre ; 15 niveaux suffisent.
Pour changer un nom, une valeur ou une icône : modifier ARBRES, puis lancer
    python tools/build_skills.py
"""
import json, os

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEST = os.path.join(REPO, "config", "puffish_skills")
NIVEAUX = 15
# Expérience demandée pour passer du niveau n au suivant.
COURBE = "100 + 60 * level ^ 1.6"

# nom court : (attribut, opération, texte ; {} = valeur affichée)
A = "addition"
P = "multiply_base"
EFFETS = {
    "casse": ("minecraft:player.block_break_speed", P, "Casse les blocs {} plus vite"),
    "portee": ("minecraft:player.block_interaction_range", A, "Pose et casse {} bloc plus loin"),
    "marche": ("minecraft:generic.movement_speed", P, "Vitesse de déplacement {}"),
    "terrain": ("minecraft:generic.movement_efficiency", A, "Ralentit moins sur le sable des âmes et le miel ({})"),
    "marchepied": ("minecraft:generic.step_height", A, "Monte un bloc entier sans sauter"),
    "accroupi": ("minecraft:player.sneaking_speed", A, "Avance plus vite accroupi ({} de la vitesse normale)"),
    "chute": ("minecraft:generic.safe_fall_distance", A, "Tombe {} bloc(s) plus bas sans se blesser"),
    "amorti": ("minecraft:generic.fall_damage_multiplier", P, "Dégâts de chute {}"),
    "saut": ("minecraft:generic.jump_strength", P, "Saute un peu plus haut ({})"),
    "brulure": ("minecraft:generic.burning_time", P, "Reste en feu moins longtemps ({})"),
    "recul": ("minecraft:generic.knockback_resistance", A, "Résiste mieux au recul ({})"),
    "armure": ("minecraft:generic.armor", A, "Armure {}"),
    "vie": ("minecraft:generic.max_health", A, "Vie maximale {} (2 points = un cœur)"),
    "chance": ("minecraft:generic.luck", A, "Chance {}"),
    "souffle": ("minecraft:generic.oxygen_bonus", A, "Tient plus longtemps sous l'eau ({})"),
    "nage": ("minecraft:generic.water_movement_efficiency", A, "Avance plus vite dans l'eau ({})"),
    "casse_eau": ("minecraft:player.submerged_mining_speed", A, "Casse plus vite sous l'eau ({})"),
    "soin": ("apothic_attributes:healing_received", A, "Soins reçus {}"),
    "xp": ("apothic_attributes:experience_gained", A, "Expérience gagnée {}"),
    "mana": ("irons_spellbooks:max_mana", A, "Mana maximal {}"),
    "regen": ("irons_spellbooks:mana_regen", P, "Récupération du mana {}"),
    "sorts": ("irons_spellbooks:spell_power", P, "Puissance des sorts {}"),
    "incantation": ("irons_spellbooks:cast_time_reduction", A, "Incantation plus rapide ({})"),
    "recharge": ("irons_spellbooks:cooldown_reduction", A, "Recharge des sorts plus rapide ({})"),
}
POURCENT = {"casse", "marche", "terrain", "accroupi", "amorti", "saut", "brulure", "recul", "nage", "casse_eau",
            "soin", "xp", "regen", "sorts", "incantation", "recharge"}


def var(*operations):
    return {"operations": [{"type": t, **({"data": d} if d else {})} for t, d in operations]}


def bloc(motif, etat=None):
    return var(("get_broken_block_state", None), ("puffish_skills:test", {"block": motif, **({"state": etat} if etat else {})}))


def source(genre, variables, experience, **plus):
    return {"type": "puffish_skills:" + genre, "data": {"variables": variables, "experience": experience, **plus}}


# Le reste de l'expérience (blocs posés, succès des mods) est donné par
# kubejs/server_scripts/mugsmp/competences.js.
ARBRES = {
    "mineur": {
        "titre": "Mineur", "icone": "minecraft:iron_pickaxe", "fond": "minecraft:textures/block/deepslate.png",
        "gagne": "Mine de la pierre et surtout des minerais.",
        "sources": [source("break_block", {
            "minerai": bloc("#c:ores"), "roche": bloc("#minecraft:base_stone_overworld"),
            "nether": bloc("#minecraft:base_stone_nether")}, "minerai * 4 + (roche + nether) * 0.1")],
        "racine": ("Premier coup de pioche", "minecraft:stone_pickaxe", [("casse", .04)]),
        "branches": [
            [("Poignet solide", "minecraft:copper_ingot", [("casse", .04)]), ("Cadence", "minecraft:iron_ingot", [("casse", .04)]),
             ("Coup sec", "minecraft:gold_ingot", [("casse", .04)]), ("Marteau-piqueur", "minecraft:diamond_pickaxe", [("casse", .04)])],
            [("Genoux en acier", "minecraft:iron_boots", [("chute", 1)]), ("Casque de chantier", "minecraft:iron_helmet", [("armure", 1)]),
             ("Bien campé", "minecraft:anvil", [("recul", .05)]), ("Peau de pierre", "minecraft:deepslate", [("armure", 1)])],
            [("Poumons de mineur", "minecraft:turtle_helmet", [("souffle", .5)]), ("Galerie noyée", "minecraft:water_bucket", [("casse_eau", .1)]),
             ("Ignifugé", "minecraft:magma_block", [("brulure", -.15)]), ("Tout-terrain", "minecraft:soul_sand", [("terrain", .15)])]],
        "sommet": ("Cœur de la montagne", "minecraft:netherite_pickaxe", [("casse", .08), ("portee", .5)]),
    },
    "batisseur": {
        "titre": "Bâtisseur", "icone": "minecraft:bricks", "fond": "minecraft:textures/block/oak_planks.png",
        "gagne": "Pose des blocs et réussis les succès de Create et des mods de machines.",
        "sources": [],
        "racine": ("Première pierre", "minecraft:cobblestone", [("portee", .25)]),
        "branches": [
            [("Bras long", "minecraft:stick", [("portee", .25)]), ("Bras plus long", "minecraft:blaze_rod", [("portee", .25)]),
             ("Grue", "minecraft:chain", [("portee", .25)]), ("Gros bras", "minecraft:lever", [("portee", .25)])],
            [("Pied sûr", "minecraft:leather_boots", [("accroupi", .1)]), ("Échafaudeur", "minecraft:scaffolding", [("chute", 2)]),
             ("Équilibriste", "minecraft:ladder", [("accroupi", .1)]), ("Monte-marche", "minecraft:oak_stairs", [("marchepied", .4)])],
            [("Coup de main", "minecraft:iron_shovel", [("casse", .03)]), ("Pressé", "minecraft:sugar", [("marche", .02)]),
             ("Démolition", "minecraft:tnt", [("casse", .03)]), ("Chef de chantier", "minecraft:golden_helmet", [("marche", .02)])]],
        "sommet": ("Architecte", "minecraft:spyglass", [("portee", .5), ("chute", 3)]),
    },
    "artisan": {
        "titre": "Artisan", "icone": "minecraft:bread", "fond": "minecraft:textures/block/hay_block_side.png",
        "gagne": "Récolte, cuisine, mange et pêche.",
        "sources": [
            source("break_block", {"mur7": var(("get_broken_block_state", None), ("puffish_skills:test", {"block": "#minecraft:crops", "state": {"age": "7"}})),
                                   "mur3": bloc("minecraft:beetroots", {"age": "3"})}, "mur7 + mur3"),
            source("eat_food", {"faim": var(("get_eaten_item_stack", None), ("get_item", None), ("get_nutrition", None))}, "faim"),
            source("craft_item", {"plat": var(("get_crafted_item_stack", None), ("puffish_skills:test", {"item": "#c:foods"}))}, "plat * 2"),
            source("smelt_item", {"plat": var(("get_smelted_item_stack", None), ("puffish_skills:test", {"item": "#c:foods"}))}, "plat"),
            source("fish_item", {"prise": var(("get_fished_item_stack", None), ("get_count", None))}, "prise * 8")],
        "racine": ("Tablier propre", "minecraft:wheat", [("soin", .03)]),
        "branches": [
            [("Bon coup de fourchette", "minecraft:cooked_beef", [("soin", .04)]), ("Bien nourri", "minecraft:pumpkin_pie", [("vie", 1)]),
             ("Recette de famille", "minecraft:rabbit_stew", [("soin", .04)]), ("Santé de fer", "minecraft:golden_carrot", [("vie", 1)])],
            [("Appât", "minecraft:string", [("chance", .25)]), ("Apnée", "minecraft:kelp", [("souffle", .5)]),
             ("Bon coin", "minecraft:fishing_rod", [("chance", .25)]), ("Pied marin", "minecraft:oak_boat", [("nage", .1)])],
            [("Curieux", "minecraft:book", [("xp", .04)]), ("Appliqué", "minecraft:writable_book", [("xp", .04)]),
             ("Expérimenté", "minecraft:experience_bottle", [("xp", .04)]), ("Maître artisan", "minecraft:emerald", [("xp", .04)])]],
        "sommet": ("Chef étoilé", "minecraft:cake", [("vie", 1), ("chance", .25)]),
    },
    "aventurier": {
        "titre": "Aventurier", "icone": "minecraft:compass", "fond": "minecraft:textures/block/mossy_cobblestone.png",
        "gagne": "Combats des monstres, seul ou à plusieurs, et réussis des succès d'exploration.",
        "sources": [source("shared_kill_entity", {
            "vie": var(("get_killed_living_entity", None), ("get_max_health", None)), "part": var(("get_share", None))},
            "min(vie / 8, 60) * part", anti_farming={"limit_per_chunk": 15, "reset_after_seconds": 300})],
        "racine": ("Sac sur le dos", "minecraft:bundle", [("marche", .02)]),
        "branches": [
            [("Bonnes chaussures", "minecraft:leather_boots", [("marche", .02)]), ("Détente", "minecraft:rabbit_foot", [("saut", .05)]),
             ("Second souffle", "minecraft:sugar", [("marche", .02)]), ("Coureur des bois", "minecraft:oak_sapling", [("marche", .02)])],
            [("Dur à cuire", "minecraft:shield", [("vie", 1)]), ("Ancré", "minecraft:iron_block", [("recul", .05)]),
             ("Cicatrices", "minecraft:iron_sword", [("vie", 1)]), ("Vétéran", "minecraft:diamond_chestplate", [("vie", 1)])],
            [("Roulade", "minecraft:feather", [("chute", 1)]), ("Nageur", "minecraft:cod", [("nage", .1)]),
             ("Plongeur", "minecraft:heart_of_the_sea", [("souffle", 1)]), ("Chat perché", "minecraft:string", [("amorti", -.1)])]],
        "sommet": ("Légende du serveur", "minecraft:totem_of_undying", [("vie", 2), ("marche", .02)]),
    },
    "mage": {
        "titre": "Mage", "icone": "irons_spellbooks:arcane_essence", "fond": "minecraft:textures/block/amethyst_block.png",
        "gagne": "Blesse des créatures avec de la magie et réussis les succès des mods de magie.",
        "sources": [source("deal_damage", {
            "degats": var(("get_dealt_damage", None)), "magie": var(("get_damage_source", None), ("puffish_skills:is_magic", None)),
            # Le mannequin d'entraînement ne donne rien : on le repose à volonté.
            "mannequin": var(("get_damaged_living_entity", None), ("get_type", None),
                             ("puffish_skills:test", {"entity_type": "dummmmmmy:target_dummy"}))},
            "min(degats, 60) * magie * (1 - mannequin) * 0.25", anti_farming_per_entity={"limit_per_entity": 200, "reset_after_seconds": 300})],
        "racine": ("Première étincelle", "minecraft:amethyst_shard", [("mana", 10)]),
        "branches": [
            [("Petite réserve", "minecraft:glass_bottle", [("mana", 10)]), ("Fiole pleine", "minecraft:lapis_lazuli", [("mana", 10)]),
             ("Puits de mana", "minecraft:cauldron", [("mana", 10)]), ("Océan intérieur", "minecraft:prismarine_crystals", [("mana", 10)])],
            [("Respiration", "minecraft:feather", [("regen", .03)]), ("Méditation", "minecraft:candle", [("regen", .03)]),
             ("Flux", "minecraft:glowstone_dust", [("regen", .03)]), ("Marée", "minecraft:nautilus_shell", [("regen", .03)])],
            [("Concentration", "minecraft:book", [("sorts", .02)]), ("Langue déliée", "minecraft:writable_book", [("incantation", .04)]),
             ("Focalisation", "minecraft:ender_eye", [("sorts", .02)]), ("Savoir ancien", "minecraft:enchanted_book", [("sorts", .02)])]],
        "sommet": ("Archimage", "minecraft:nether_star", [("sorts", .03), ("recharge", .05)]),
    },
}


def texte(nom, valeur):
    signe = "+" if valeur > 0 else "-"
    if nom in POURCENT:
        v = f"{signe}{round(abs(valeur) * 100)} %"
        if nom in ("casse",):
            v = v.lstrip("+")
    else:
        v = f"{abs(valeur):g}".replace(".", ",")
        if nom not in ("portee", "chute"):
            v = signe + v
    return EFFETS[nom][2].format(v)


def ecrire(chemin, contenu):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(contenu, ensure_ascii=False, indent=1) + "\n")


def generer():
    for nom, arbre in ARBRES.items():
        definitions, competences, liens = {}, {}, []

        def ajoute(cle, donnees, x, y, **plus):
            titre, icone, effets = donnees
            definitions[cle] = {
                "title": titre, "description": "\n".join(texte(*e) for e in effets),
                "icon": {"type": "item", "data": {"item": icone}},
                "rewards": [{"type": "puffish_skills:attribute",
                             "data": {"attribute": EFFETS[n][0], "operation": EFFETS[n][1], "value": v}} for n, v in effets],
                **plus}
            competences[cle] = {"definition": cle, "x": x, "y": y, "root": cle == "racine"}

        ajoute("racine", arbre["racine"], 0, 0, frame={"type": "advancement", "data": {"frame": "goal"}})
        for i, branche in enumerate(arbre["branches"]):
            assert len(branche) == 4
            avant = "racine"
            for j, donnees in enumerate(branche):
                cle = f"branche_{i + 1}_{j + 1}"
                ajoute(cle, donnees, (i - 1) * 56, -40 * (j + 1))
                liens.append([avant, cle])
                avant = cle
            liens.append([avant, "sommet"])
        # Racine + 12 compétences + sommet (2 points) = 15 points.
        ajoute("sommet", arbre["sommet"], 0, -208, cost=2, required_spent_points=13,
               frame={"type": "advancement", "data": {"frame": "challenge"}})
        base = os.path.join(DEST, "categories", nom)
        ecrire(os.path.join(base, "category.json"), {
            "title": arbre["titre"], "description": arbre["gagne"], "icon": {"type": "item", "data": {"item": arbre["icone"]}},
            "unlocked_by_default": True,
            "background": {"texture": arbre["fond"], "width": 16, "height": 16, "position": "tile"}})
        ecrire(os.path.join(base, "definitions.json"), definitions)
        ecrire(os.path.join(base, "skills.json"), competences)
        ecrire(os.path.join(base, "connections.json"), {"normal": {"bidirectional": liens}})
        ecrire(os.path.join(base, "experience.json"), {
            "level_limit": NIVEAUX, "experience_per_level": {"type": "expression", "data": {"expression": COURBE}},
            "sources": arbre["sources"]})
    ecrire(os.path.join(DEST, "config.json"), {"version": 3, "show_warnings": True, "categories": list(ARBRES)})
    print(f"{len(ARBRES)} arbres écrits dans config/puffish_skills")


if __name__ == "__main__":
    generer()
