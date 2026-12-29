"""Génère le livre de quêtes FTB Quests de MugSMP dans config/ftbquests/quests.

Trois sources, toutes dans quetes/ :
- structure/<chapitre>.json : la STRUCTURE d'un chapitre (quêtes, tâches,
  dépendances, positions, icônes). Format décrit dans quetes/FORMAT.md.
- structure/_groupes.json : les groupes de chapitres, dans l'ordre.
- structure/_lieux.json : les listes de structures et de biomes des quêtes
  « trouver tel endroit », écrites en étiquettes dans kubejs/data/mugsmp.
- structure/_recompenses.json : les récompenses au choix, par voie et par palier.
- textes/<chapitre>.txt : les TEXTES, écrits à la main (titre, sous-titre,
  description). L'outil crée et complète ces fichiers, sans toucher à ce qui
  y est déjà écrit.

    python tools/build_quests.py            génère le livre
    python tools/build_quests.py --verifier ne génère rien, liste seulement les erreurs
    python tools/build_quests.py --verifier quetes/structure/create.json   (un seul chapitre)

Les identifiants sont calculés à partir de la clé de chaque quête : ils ne
changent pas d'une génération à l'autre et la progression des joueurs est gardée.
Chaque objet et créature est vérifié contre quetes/outils/ids.json.
"""
import glob
import hashlib
import json
import math
import os
import re
import shutil
import sys

RACINE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SORTIE = os.path.join(RACINE, "config", "ftbquests", "quests")
STRUCTURE = os.path.join(RACINE, "quetes", "structure")
TEXTES = os.path.join(RACINE, "quetes", "textes")
IDS = os.path.join(RACINE, "quetes", "outils", "ids.json")
LIEUX = os.path.join(STRUCTURE, "_lieux.json")
RECOMPENSES = os.path.join(STRUCTURE, "_recompenses.json")
ETIQUETTES = os.path.join(RACINE, "kubejs", "data", "mugsmp", "tags", "worldgen")

# Quêtes remplies par le script des paliers quand un palier s'ouvre.
PALIERS = {2: "p_palier2", 3: "p_palier3", 4: "p_palier4"}
FORMES = {"circle", "square", "rsquare", "diamond", "pentagon", "hexagon", "octagon", "heart", "gear"}
ECART = 0.4  # espace minimal entre deux quêtes, en cases


def ident(cle):
    brut = hashlib.sha1(("mugsmp:" + cle).encode()).hexdigest().upper()[:16]
    return "01234567"[int(brut[0], 16) % 8] + brut[1:]


def q(texte):
    return json.dumps(texte, ensure_ascii=False)


def snbt(valeur, niveau=0):
    marge = "\t" * (niveau + 1)
    if isinstance(valeur, dict):
        if not valeur:
            return "{ }"
        lignes = ["%s%s: %s" % (marge, c if c.replace("_", "").isalnum() else q(c), snbt(v, niveau + 1)) for c, v in valeur.items()]
        return "{\n" + "\n".join(lignes) + "\n" + "\t" * niveau + "}"
    if isinstance(valeur, list):
        if not valeur:
            return "[ ]"
        return "[\n" + "\n".join(marge + snbt(v, niveau + 1) for v in valeur) + "\n" + "\t" * niveau + "]"
    if isinstance(valeur, bool):
        return "true" if valeur else "false"
    if isinstance(valeur, tuple):  # (nombre, suffixe)
        return "%s%s" % valeur
    if isinstance(valeur, (int, float)):
        return str(valeur)
    return q(valeur)


def charger():
    """Renvoie (groupes, chapitres). Chaque chapitre est le contenu de son JSON."""
    with open(os.path.join(STRUCTURE, "_groupes.json"), encoding="utf-8") as f:
        groupes = json.load(f)
    chapitres = []
    for chemin in sorted(glob.glob(os.path.join(STRUCTURE, "*.json"))):
        if os.path.basename(chemin).startswith("_"):
            continue
        with open(chemin, encoding="utf-8") as f:
            chapitre = json.load(f)
        chapitre["_fichier"] = os.path.basename(chemin)
        chapitres.append(chapitre)
    rang = {g["nom"]: i for i, g in enumerate(groupes)}
    chapitres.sort(key=lambda c: (rang.get(c.get("groupe"), 99), c.get("ordre", 0), c["nom"]))
    return groupes, chapitres


def objet_connu(connus, genre, nom):
    return nom.startswith("minecraft:") or nom in connus[genre]


COULEURS = ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray",
            "cyan", "purple", "blue", "brown", "green", "red", "black")


def variantes(motif, connus):
    """Objets réels couverts par un motif contenant {bois} ou {couleur}."""
    if motif.startswith("minecraft:{bois}"):  # ids.json ne contient pas les objets du jeu de base
        return [motif.replace("{bois}", b) for b in ("oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
                                                     "mangrove", "cherry", "bamboo", "crimson", "warped")]
    if "{couleur}" in motif:
        return [i for i in (motif.replace("{couleur}", c) for c in COULEURS) if i in connus["items"]]
    bois = {i.split(":")[1][:-7] for i in connus["items"] if i.endswith("_planks")}
    bois |= {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped"}
    return sorted(i for i in (motif.replace("{bois}", b) for b in bois) if i in connus["items"])


def tache(cle, numero, t, connus, erreurs):
    base = {"id": ident("%s/tache%d" % (cle, numero))}
    genre = t[0]
    if genre == "item":
        if not objet_connu(connus, "items", t[1]):
            erreurs.append("%s : objet inconnu %s" % (cle, t[1]))
        base.update({"type": "item", "item": {"id": t[1], "count": 1}})
        if len(t) > 2 and t[2] > 1:
            base["count"] = (int(t[2]), "L")
        if len(t) > 3:
            # Objet précis, par exemple un modèle de données de zombie : ces composants sont exigés.
            base["item"]["components"] = t[3]
            base["match_components"] = "fuzzy"
    elif genre == "don":
        # Les objets sont pris au joueur, en autant de fois qu'il veut.
        if not objet_connu(connus, "items", t[1]):
            erreurs.append("%s : objet inconnu %s" % (cle, t[1]))
        if len(t) < 4 or not t[3]:
            erreurs.append("%s : la tâche « don » %s n'a pas de libellé" % (cle, t[1]))
        base.update({"type": "item", "item": {"id": t[1], "count": 1}, "count": (int(t[2]), "L"), "consume_items": True})
    elif genre == "script":
        # Validée par un script KubeJS avec /ftbquests change_progress.
        if len(t) < 2 or not t[1]:
            erreurs.append("%s : la tâche « script » n'a pas de libellé" % cle)
        base.update({"type": "custom"})
    elif genre == "choix":
        # N'importe quelle variante de bois ou de couleur (filtre de FTB Filter System).
        trouves = variantes(t[1], connus)
        if len(trouves) < 2:
            erreurs.append("%s : le motif %s ne couvre pas au moins deux objets" % (cle, t[1]))
        if len(t) < 4 or not t[3]:
            erreurs.append("%s : la tâche « choix » %s n'a pas de libellé" % (cle, t[1]))
        filtre = "item(/^(%s)$/)" % "|".join(trouves)
        base.update({"type": "item", "item": {"id": "ftbfiltersystem:smart_filter", "count": 1,
                                              "components": {"ftbfiltersystem:filter": filtre}}})
        if t[2] > 1:
            base["count"] = (int(t[2]), "L")
    elif genre == "kill":
        if not objet_connu(connus, "ents", t[1]):
            erreurs.append("%s : créature inconnue %s" % (cle, t[1]))
        base.update({"type": "kill", "entity": t[1], "value": (int(t[2]) if len(t) > 2 else 1, "L")})
    elif genre == "dim":
        base.update({"type": "dimension", "dimension": t[1]})
    elif genre == "succes":
        # Remplie toute seule quand le joueur a obtenu ce succès (progrès) d'un mod.
        if t[1] not in connus["succes"]:
            erreurs.append("%s : succès inconnu %s" % (cle, t[1]))
        if len(t) < 3 or not t[2]:
            erreurs.append("%s : la tâche « succes » %s n'a pas de libellé" % (cle, t[1]))
        base.update({"type": "advancement", "advancement": t[1], "criterion": ""})
    elif genre == "parmi":
        # N'importe quel objet d'une liste.
        for objet in t[1]:
            if not objet_connu(connus, "items", objet):
                erreurs.append("%s : objet inconnu %s" % (cle, objet))
        if len(t) < 4 or not t[3]:
            erreurs.append("%s : la tâche « parmi » n'a pas de libellé" % cle)
        filtre = "item(/^(%s)$/)" % "|".join(t[1])
        base.update({"type": "item", "item": {"id": "ftbfiltersystem:smart_filter", "count": 1,
                                              "components": {"ftbfiltersystem:filter": filtre}}})
        if t[2] > 1:
            base["count"] = (int(t[2]), "L")
    elif genre in ("structure", "biome"):
        # Remplie toute seule quand le joueur entre dans la structure ou le biome.
        if t[1] not in connus[genre + "s"]:
            erreurs.append("%s : %s inconnu(e) %s" % (cle, genre, t[1]))
        if len(t) < 3 or not t[2]:
            erreurs.append("%s : la tâche « %s » %s n'a pas de libellé" % (cle, genre, t[1]))
        base.update({"type": genre, genre: t[1]})
    elif genre == "stat":
        # Remplie quand une statistique du jeu atteint une valeur.
        if len(t) < 4 or not t[3]:
            erreurs.append("%s : la tâche « stat » %s n'a pas de libellé" % (cle, t[1]))
        base.update({"type": "stat", "stat": t[1], "value": int(t[2])})
    elif genre == "check":
        base.update({"type": "checkmark"})
    elif genre == "palier":
        base.update({"type": "custom"})
    else:
        erreurs.append("%s : tâche de genre inconnu %s" % (cle, genre))
    return base


# Pièces de Create Numismatics, de la plus grosse à la plus petite, en dinars.
PIECES = (("crown", 512), ("cog", 64), ("sprocket", 16), ("bevel", 8), ("spur", 1))
# Dinars donnés par point d'expérience de la quête.
# 1 dinar en jeu = 1 dinar algérien : tout le livre vaut environ trois SNMG.
DINARS_PAR_XP = 0.5


def pieces(cle, quete):
    """Récompense en argent. Les quêtes à simple case à cocher n'en donnent pas."""
    if all(t[0] in ("check", "palier") for t in quete["taches"]):
        return []
    reste, sortie = round(quete["xp"] * DINARS_PAR_XP), []
    for nom, valeur in PIECES:
        nombre, reste = divmod(reste, valeur)
        if nombre:
            sortie.append({"id": ident("%s/piece/%s" % (cle, nom)), "type": "item", "count": nombre,
                           "item": {"id": "numismatics:" + nom, "count": 1}})
    return sortie


# Récompense au choix, en plus de l'expérience et des pièces : les étapes
# importantes (XP_CHOIX) et les boss ouvrent une liste où le joueur prend un
# objet. À partir de XP_GRAND, les quantités sont doublées.
XP_CHOIX, XP_GRAND, XP_BOSS = 100, 200, 150
VOIES = {"tech": "tech", "magie": "magie", "aventure": "aventure", "artisan": "artisan"}


def palier_de(cle, quetes, vus=None):
    """Palier à partir duquel une quête est faisable, d'après ses dépendances."""
    vus = vus if vus is not None else {}
    if cle not in vus:
        vus[cle] = 1
        propre = next((p for p, c in PALIERS.items() if c == cle), 1)
        quete = quetes.get(cle, {})
        avant = sorted(palier_de(d, quetes, vus) for d in quete.get("apres", []))
        vus[cle] = max([propre] + avant[:quete.get("minimum") or None])
    return vus[cle]


def table_de(chapitre, quete, palier):
    """Nom de la liste de récompenses au choix d'une quête, ou None."""
    demande = quete.get("recompense")
    if demande == "aucune" or (not demande and all(t[0] in ("check", "palier") for t in quete["taches"])):
        return None
    if demande == "boss" or (not demande and quete["xp"] >= XP_BOSS and any(t[0] == "kill" for t in quete["taches"])):
        return "boss/%d" % palier
    if not demande and quete["xp"] < XP_CHOIX:
        return None
    grand = demande == "grande" or quete["xp"] >= XP_GRAND
    return "%s%s/%d" % ("grand/" if grand else "", VOIES.get(chapitre["groupe"], "aventure"), palier)


def tables_de_recompenses():
    """{nom: [(objet, quantité)]} pour toutes les voies et tous les paliers."""
    with open(RECOMPENSES, encoding="utf-8") as f:
        listes = json.load(f)
    tables = {}
    for voie, paliers in listes.items():
        for palier, objets in paliers.items():
            tables["%s/%s" % (voie, palier)] = [tuple(o) for o in objets]
            if voie != "boss":
                tables["grand/%s/%s" % (voie, palier)] = [(o, n * 2) for o, n in objets]
    return tables


def lieux(connus, erreurs):
    """{chemin de l'étiquette: [valeurs]} ; complète connus avec ces étiquettes."""
    with open(LIEUX, encoding="utf-8") as f:
        brut = json.load(f)
    sortie = {}
    for genre, listes in (("structure", brut["structures"]), ("biome", brut["biomes"])):
        reels = connus[genre + "s"]
        for nom, valeurs in listes.items():
            trouves = []
            for v in ([valeurs] if isinstance(valeurs, str) else valeurs):
                ids = sorted(i for i in reels if i.startswith(v[:-1])) if v.endswith(":*") else [v]
                if not ids or any(i not in reels for i in ids):
                    erreurs.append("_lieux.json : %s inconnu(e) %s" % (genre, v))
                trouves += ids
            sortie["%s/quetes/%s" % (genre, nom)] = trouves
        connus[genre + "s"] = reels | {"#mugsmp:quetes/" + nom for nom in listes}
    return sortie


def decrire(t):
    if t[0] == "choix":
        return "obtenir %s x%d (%s)" % (t[1], t[2], t[3])
    if t[0] == "item":
        return "obtenir %s x%d" % (t[1], t[2] if len(t) > 2 else 1)
    if t[0] == "don":
        return "donner %s x%d (objets repris)" % (t[1], t[2])
    if t[0] == "kill":
        return "vaincre %s x%d" % (t[1], t[2] if len(t) > 2 else 1)
    if t[0] == "dim":
        return "entrer dans " + t[1]
    if t[0] == "succes":
        return "%s (validée par le succès %s)" % (t[2], t[1])
    if t[0] == "parmi":
        return "obtenir x%d (%s)" % (t[2], t[3])
    if t[0] in ("structure", "biome"):
        return "%s (validée en y entrant)" % t[2]
    if t[0] == "stat":
        return "%s (validée toute seule)" % t[3]
    if t[0] == "palier":
        return "remplie par le serveur à l'ouverture du palier"
    return "case à cocher"


# --------------------------------------------------------------------------
# Textes : un fichier par chapitre dans quetes/textes/
# --------------------------------------------------------------------------
ENTETE = """# Textes du chapitre « %s » du livre de quêtes de MugSMP.
#
# Ce fichier est à vous. Après une modification :  python tools/build_quests.py
#
# Une section par quête : [clé], puis « titre: », « sous-titre: », puis le texte.
# - sous-titre : la phrase courte affichée sous le titre (peut rester vide).
# - une ligne vide sépare deux paragraphes ; une ligne qui commence par # est ignorée.
# Les lignes « # tâche », « # après », « # facultative » et « # note » sont
# réécrites par l'outil ; tout le reste est gardé tel quel.
"""
AUTO = ("# tâche", "# après", "# facultative", "# note", "#====")


def lire_fichier_textes(chemin):
    """Renvoie ({clé: (titre, sous-titre, [paragraphes])}, {clé: [lignes brutes gardées]})."""
    textes, bruts = {}, {}
    etat = {"cle": None, "titre": "", "sous": "", "paras": [], "courant": []}

    def fermer():
        if etat["courant"]:
            etat["paras"].append(" ".join(etat["courant"]))
        if etat["cle"] is not None:
            textes[etat["cle"]] = (etat["titre"], etat["sous"], list(etat["paras"]))

    if not os.path.isfile(chemin):
        return textes, bruts
    with open(chemin, encoding="utf-8") as f:
        for brute in f:
            brute = brute.rstrip("\n")
            ligne = brute.strip()
            if ligne.startswith("[") and ligne.endswith("]"):
                fermer()
                etat = {"cle": ligne[1:-1].strip(), "titre": "", "sous": "", "paras": [], "courant": []}
                bruts[etat["cle"]] = []
                continue
            if etat["cle"] is None:
                continue
            if not ligne.startswith(AUTO):
                bruts[etat["cle"]].append(brute)
            if ligne.startswith("#"):
                continue
            debut = not etat["paras"] and not etat["courant"]
            if ligne.lower().startswith("titre:") and not etat["titre"] and debut:
                etat["titre"] = ligne[6:].strip()
            elif ligne.lower().startswith("sous-titre:") and debut:
                etat["sous"] = ligne[11:].strip()
            elif not ligne:
                if etat["courant"]:
                    etat["paras"].append(" ".join(etat["courant"]))
                    etat["courant"] = []
            else:
                etat["courant"].append(ligne)
    fermer()
    for lignes in bruts.values():
        while lignes and not lignes[-1].strip():
            lignes.pop()
    return textes, bruts


def ecrire_fichier_textes(chemin, chapitre, bruts):
    """Réécrit le fichier dans l'ordre de la structure, en gardant ce qui est écrit."""
    def section(cle, defaut, commentaires=()):
        lignes = bruts.get(cle) or ["titre: " + defaut, "sous-titre:"]
        return "\n".join(["[%s]" % cle] + list(commentaires) + lignes) + "\n\n"

    sortie = [ENTETE % chapitre["nom"], section("chapitre:" + chapitre["nom"], chapitre.get("repere", chapitre["nom"]))]
    connues = {"chapitre:" + chapitre["nom"]}
    for quete in chapitre["quetes"]:
        connues.add(quete["cle"])
        notes = ["# tâche : " + decrire(t) for t in quete["taches"]]
        if quete.get("apres"):
            notes.append("# après : " + ", ".join(quete["apres"]))
        if quete.get("facultative"):
            notes.append("# facultative")
        if quete.get("note"):
            notes.append("# note : " + quete["note"])
        sortie.append(section(quete["cle"], quete.get("repere", quete["cle"]), notes))
    perdues = [c for c in bruts if c not in connues and any(
        l.strip() and not l.strip().startswith("#") and not l.strip().lower().startswith(("titre:", "sous-titre:")) for l in bruts[c])]
    if perdues:
        sortie.append("#" + "=" * 70 + "\n#==== Sections dont la quête n'existe plus (texte gardé, à reprendre ou supprimer)\n")
        sortie += [section(c, c) for c in perdues]
    contenu = "\n".join(sortie)
    ancien = open(chemin, encoding="utf-8").read() if os.path.isfile(chemin) else None
    if contenu != ancien:
        with open(chemin, "w", encoding="utf-8", newline="\n") as f:
            f.write(contenu)


# --------------------------------------------------------------------------
def taille_image(image, connus):
    """(largeur, hauteur) en cases, aux proportions du fichier d'origine."""
    l, h = connus["images"][image["image"]]
    return image["h"] * l / h, image["h"]


def verifier(chapitres, groupes, connus):
    """Renvoie la liste des erreurs de structure, chacune préfixée par sa clé ou son chapitre."""
    erreurs, cles = [], {}
    noms_groupes = {g["nom"] for g in groupes}
    for chapitre in chapitres:
        for quete in chapitre["quetes"]:
            if quete["cle"] in cles:
                erreurs.append("%s : clé en double (%s et %s)" % (quete["cle"], cles[quete["cle"]], chapitre["nom"]))
            cles[quete["cle"]] = chapitre["nom"]
    for chapitre in chapitres:
        ou = chapitre["nom"]
        if chapitre.get("groupe") not in noms_groupes:
            erreurs.append("%s : groupe inconnu %r" % (ou, chapitre.get("groupe")))
        if not objet_connu(connus, "items", chapitre.get("icone", "")):
            erreurs.append("%s : icône de chapitre inconnue %r" % (ou, chapitre.get("icone")))
        places = []
        for quete in chapitre["quetes"]:
            cle = quete["cle"]
            for champ in ("x", "y", "taches", "xp", "repere", "icone"):
                if champ not in quete:
                    erreurs.append("%s : champ « %s » manquant" % (cle, champ))
            if not quete.get("taches"):
                erreurs.append("%s : aucune tâche" % cle)
            for i, t in enumerate(quete.get("taches", [])):
                tache(cle, i, t, connus, erreurs)
            for objet, _ in quete.get("cadeaux", []):
                if not objet_connu(connus, "items", objet):
                    erreurs.append("%s : cadeau inconnu %s" % (cle, objet))
            if quete.get("minimum", 0) > len(quete.get("apres", [])):
                erreurs.append("%s : minimum plus grand que le nombre de quêtes demandées" % cle)
            if quete.get("icone") and not objet_connu(connus, "items", quete["icone"]):
                erreurs.append("%s : icône inconnue %s" % (cle, quete["icone"]))
            if quete.get("forme") and quete["forme"] not in FORMES:
                erreurs.append("%s : forme inconnue %s" % (cle, quete["forme"]))
            for d in quete.get("apres", []):
                if d not in cles:
                    erreurs.append("%s : dépendance inconnue %s" % (cle, d))
            places.append((cle, float(quete.get("x", 0)), float(quete.get("y", 0)), float(quete.get("taille", 1))))
        for rappel in chapitre.get("rappels", []):
            if rappel["quete"] not in cles:
                erreurs.append("%s : rappel vers une quête inconnue %s" % (ou, rappel["quete"]))
            places.append(("rappel " + rappel["quete"], float(rappel["x"]), float(rappel["y"]), 1.5))
        for image in chapitre.get("images", []):
            if image["image"] not in connus["images"]:
                erreurs.append("%s : image inconnue %s" % (ou, image["image"]))
                continue
            largeur, hauteur = taille_image(image, connus)
            for nom, x, y, taille in places:
                if abs(x - image["x"]) < (largeur + taille) / 2 and abs(y - image["y"]) < (hauteur + taille) / 2:
                    erreurs.append("%s : l'image %s recouvre %s" % (ou, image["image"], nom))
        for i, a in enumerate(places):
            for b in places[i + 1:]:
                if max(abs(a[1] - b[1]), abs(a[2] - b[2])) < (a[3] + b[3]) / 2 + ECART:
                    erreurs.append("%s : %s et %s sont trop proches" % (ou, a[0], b[0]))
    return erreurs


def lignes_masquees(chapitre):
    """{clé: [dépendances dont la ligne est masquée]}.

    Le jeu trace une ligne vers chaque dépendance présente dans le chapitre, et
    vers tous les rappels d'une même quête. On masque celles qui sont longues ou
    qui passent sur une autre quête ; elles réapparaissent au survol de la quête.
    "lignes": false dans la structure les masque toutes.
    """
    places = {}
    for quete in chapitre["quetes"]:
        places.setdefault(quete["cle"], []).append((float(quete["x"]), float(quete["y"]), float(quete.get("taille", 1))))
    for rappel in chapitre.get("rappels", []):
        places.setdefault(rappel["quete"], []).append((float(rappel["x"]), float(rappel["y"]), 1.5))
    points = [p for liste in places.values() for p in liste]

    def longueur(a, b):
        return math.hypot(a[0] - b[0], a[1] - b[1])

    def croise(a, b):
        for c in points:
            if c in (a, b):
                continue
            t = ((c[0] - a[0]) * (b[0] - a[0]) + (c[1] - a[1]) * (b[1] - a[1])) / (longueur(a, b) ** 2 or 1)
            if 0 < t < 1 and longueur(c, (a[0] + t * (b[0] - a[0]), a[1] + t * (b[1] - a[1]))) < c[2] * 0.45:
                return True
        return False

    masquees = {}
    for quete in chapitre["quetes"]:
        ici = places[quete["cle"]][0]
        deps = [d for d in quete.get("apres", []) if d in places]
        loin = {d: max(longueur(ici, p) for p in places[d]) for d in deps}
        proche = min(loin.values(), default=0)
        cachees = []
        for d in deps:
            droite = all(abs(ici[0] - p[0]) < 0.1 or abs(ici[1] - p[1]) < 0.1 for p in places[d])
            gene = any(croise(ici, p) for p in places[d])
            limite = 12 if loin[d] <= proche + 0.05 else 5
            if quete.get("lignes") is False or loin[d] > limite or (gene and not (droite and loin[d] <= 6)):
                cachees.append(d)
        if cachees:
            masquees[quete["cle"]] = cachees
    return masquees


def main():
    groupes, chapitres = charger()
    with open(IDS, encoding="utf-8") as f:
        brut = json.load(f)
    connus = {c: set(brut[c]) for c in ("items", "ents", "succes", "structures", "biomes")}
    connus["images"] = brut["images"]
    erreurs = []
    etiquettes = lieux(connus, erreurs)
    tables = tables_de_recompenses()
    for nom, objets in tables.items():
        erreurs += ["_recompenses.json : objet inconnu %s" % o for o, _ in objets if not objet_connu(connus, "items", o)]
    erreurs += verifier(chapitres, groupes, connus)
    if "--verifier" in sys.argv:
        cible = sys.argv[sys.argv.index("--verifier") + 1:]
        if cible:
            fichier = os.path.basename(cible[0])
            concernes = {c["nom"] for c in chapitres if c["_fichier"] == fichier}
            cles = {qu["cle"] for c in chapitres if c["nom"] in concernes for qu in c["quetes"]}
            erreurs = [e for e in erreurs if e.split(" : ")[0] in concernes | cles]
            print("%s : %d quêtes" % (fichier, sum(len(c["quetes"]) for c in chapitres if c["nom"] in concernes)))
        for e in erreurs:
            print("ERREUR " + e)
        print("%d erreur(s)" % len(erreurs))
        return 1 if erreurs else 0

    if os.path.isdir(SORTIE):
        shutil.rmtree(SORTIE)
    os.makedirs(os.path.join(SORTIE, "chapters"))
    os.makedirs(os.path.join(SORTIE, "lang"))
    os.makedirs(TEXTES, exist_ok=True)
    for genre in ("structure", "biome"):
        shutil.rmtree(os.path.join(ETIQUETTES, genre, "quetes"), ignore_errors=True)
    for chemin, valeurs in etiquettes.items():
        chemin = os.path.join(ETIQUETTES, *chemin.split("/")) + ".json"
        os.makedirs(os.path.dirname(chemin), exist_ok=True)
        with open(chemin, "w", encoding="utf-8", newline="\n") as f:
            json.dump({"values": [{"id": v, "required": False} for v in valeurs]}, f, indent=1)
            f.write("\n")
    langue = {"file.0000000000000001.title": "MugSMP - Saison 3"}
    os.makedirs(os.path.join(SORTIE, "reward_tables"))
    for rang, (nom, objets) in enumerate(sorted(tables.items())):
        tid = ident("table/" + nom)
        langue["reward_table.%s.title" % tid] = "Récompense au choix"
        contenu = {"id": tid, "loot_size": 1, "order_index": rang, "use_title": True, "rewards": [
            {"id": ident("table/%s/%s" % (nom, o)), "type": "item", "count": n, "item": {"id": o, "count": 1}} for o, n in objets]}
        with open(os.path.join(SORTIE, "reward_tables", tid + ".snbt"), "w", encoding="utf-8", newline="\n") as f:
            f.write(snbt(contenu) + "\n")
    toutes = {quete["cle"]: quete for chapitre in chapitres for quete in chapitre["quetes"]}
    vus, choix = {}, 0
    total, sans_texte, rangs, jetees = 0, 0, {}, []

    # Groupes : leurs titres vivent dans quetes/textes/_groupes.txt
    chemin_groupes = os.path.join(TEXTES, "_groupes.txt")
    textes_groupes, bruts = lire_fichier_textes(chemin_groupes)
    with open(chemin_groupes, "w", encoding="utf-8", newline="\n") as f:
        f.write("# Titres des groupes de chapitres (colonne de gauche du livre).\n\n")
        for g in groupes:
            f.write("[groupe:%s]\n%s\n\n" % (g["nom"], "\n".join(bruts.get("groupe:" + g["nom"]) or ["titre: " + g["repere"]])))
    for g in groupes:
        langue["chapter_group.%s.title" % ident("groupe/" + g["nom"])] = textes_groupes.get("groupe:" + g["nom"], ("",))[0] or g["repere"]

    for chapitre in chapitres:
        nom = chapitre["nom"]
        chemin = os.path.join(TEXTES, nom + ".txt")
        textes, bruts = lire_fichier_textes(chemin)
        ecrire_fichier_textes(chemin, chapitre, bruts)
        cid = ident("chapitre/" + nom)
        langue["chapter.%s.title" % cid] = textes.get("chapitre:" + nom, ("",))[0] or chapitre.get("repere", nom)
        liste, masquees = [], lignes_masquees(chapitre)
        for quete in chapitre["quetes"]:
            cle = quete["cle"]
            qid = ident(cle)
            titre, sous, desc = textes.get(cle, ("", "", []))
            langue["quest.%s.title" % qid] = titre or quete.get("repere", cle)
            if sous:
                langue["quest.%s.quest_subtitle" % qid] = sous
            if desc:
                langue["quest.%s.quest_desc" % qid] = desc
            else:
                sans_texte += 1
            entree = {"id": qid, "x": (float(quete["x"]), "d"), "y": (float(quete["y"]), "d")}
            if quete.get("icone"):
                entree["icon"] = {"id": quete["icone"], "count": 1}
                if quete.get("composants"):
                    entree["icon"]["components"] = quete["composants"]
            # Un coup d'œil suffit : boss en hexagone, entrée de dimension en
            # losange, facultatif en cœur, étape clé en gros.
            genres = {t[0] for t in quete["taches"]}
            forme = quete.get("forme") or ("gear" if "palier" in genres else "hexagon" if "kill" in genres
                                           else "diamond" if "dim" in genres else "heart" if quete.get("facultative") else "")
            if forme:
                entree["shape"] = forme
            taille = quete.get("taille") or (3 if "palier" in genres else 1.5 if genres & {"kill", "dim"} else 1)
            if taille != 1:
                entree["size"] = (float(taille), "d")
            if quete.get("facultative"):
                entree["optional"] = True
            if quete.get("apres"):
                entree["dependencies"] = [ident(d) for d in quete["apres"]]
            if quete.get("minimum"):
                entree["min_required_dependencies"] = int(quete["minimum"])
            if cle in masquees:
                entree["dep_line_visibility"] = {ident(d): False for d in masquees[cle]}
            entree["tasks"] = [tache(cle, i, t, connus, jetees) for i, t in enumerate(quete["taches"])]
            for i, t in enumerate(quete["taches"]):
                if t[0] == "palier":
                    langue["task.%s.title" % ident("%s/tache%d" % (cle, i))] = "Ouverture du palier par le serveur"
                elif t[0] in ("succes", "structure", "biome"):
                    langue["task.%s.title" % ident("%s/tache%d" % (cle, i))] = t[2]
                elif t[0] == "script":
                    langue["task.%s.title" % ident("%s/tache%d" % (cle, i))] = t[1]
                elif t[0] == "item" and len(t) > 4:
                    langue["task.%s.title" % ident("%s/tache%d" % (cle, i))] = t[4]
                elif t[0] in ("stat", "don"):
                    langue["task.%s.title" % ident("%s/tache%d" % (cle, i))] = t[3]
                elif t[0] in ("choix", "parmi"):
                    langue["task.%s.title" % ident("%s/tache%d" % (cle, i))] = ("%d x " % t[2] if t[2] > 1 else "") + t[3]
            entree["rewards"] = [{"id": ident(cle + "/xp"), "type": "xp", "xp": int(quete["xp"])}] + pieces(cle, quete)
            entree["rewards"] += [{"id": ident("%s/cadeau/%s" % (cle, objet)), "type": "item", "count": nombre,
                                   "item": {"id": objet, "count": 1}} for objet, nombre in quete.get("cadeaux", [])]
            table = table_de(chapitre, quete, palier_de(cle, toutes, vus))
            if table:
                entree["rewards"].append({"id": ident(cle + "/choix"), "type": "choice", "exclude_from_claim_all": True,
                                          "table_id": (int(ident("table/" + table), 16), "L")})
                choix += 1
            liste.append(entree)
            total += 1
        liens = []
        for numero, rappel in enumerate(chapitre.get("rappels", [])):
            cible = rappel["quete"]
            liens.append({"id": ident("lien/%s/%s/%d" % (nom, cible, numero)), "linked_quest": ident(cible),
                          "shape": "gear" if cible in PALIERS.values() else "diamond", "size": (1.5, "d"),
                          "x": (float(rappel["x"]), "d"), "y": (float(rappel["y"]), "d")})
        images = []
        for image in chapitre.get("images", []):
            largeur, hauteur = taille_image(image, connus)
            images.append({"image": image["image"], "x": (float(image["x"]), "d"), "y": (float(image["y"]), "d"),
                           "width": (round(largeur, 3), "d"), "height": (float(hauteur), "d"), "rotation": (0.0, "d")})
        rang = rangs.get(chapitre["groupe"], 0)
        rangs[chapitre["groupe"]] = rang + 1
        sortie = {
            "id": cid, "filename": nom, "group": ident("groupe/" + chapitre["groupe"]), "order_index": rang,
            "icon": {"id": chapitre["icone"], "count": 1},
            "default_quest_shape": "", "default_hide_dependency_lines": False,
            "quests": liste, "quest_links": liens, "images": images,
        }
        if chapitre["quetes"]:
            sortie["autofocus_id"] = ident(chapitre["quetes"][0]["cle"])
        with open(os.path.join(SORTIE, "chapters", nom + ".snbt"), "w", encoding="utf-8", newline="\n") as f:
            f.write(snbt(sortie) + "\n")
    donnees = {
        "version": 13, "default_reward_team": False, "default_consume_items": False,
        "default_autoclaim_rewards": "disabled", "default_quest_shape": "circle",
        "default_quest_disable_jei": False, "emergency_items_cooldown": 300,
        "drop_loot_crates": False, "disable_gui": False, "grid_scale": (0.5, "d"),
        "pause_game": False, "lock_message": "", "progression_mode": "flexible",
        "detection_delay": 60, "drop_book_on_death": False, "show_lock_icons": True,
    }
    for nom, contenu in (("data.snbt", donnees),
                         ("chapter_groups.snbt", {"chapter_groups": [{"id": ident("groupe/" + g["nom"])} for g in groupes]}),
                         (os.path.join("lang", "en_us.snbt"), langue)):
        with open(os.path.join(SORTIE, nom), "w", encoding="utf-8", newline="\n") as f:
            f.write(snbt(contenu) + "\n")
    print("%d chapitres, %d quêtes -> %s" % (len(chapitres), total, SORTIE))
    print("récompenses au choix : %d, images : %d" % (choix, sum(len(c.get("images", [])) for c in chapitres)))
    print("quêtes de palier : " + json.dumps({p: ident(c) for p, c in PALIERS.items()}))
    print("quêtes sans texte : %d sur %d" % (sans_texte, total))
    for e in erreurs:
        print("ERREUR " + e)
    return 1 if erreurs else 0


if __name__ == "__main__":
    sys.exit(main())
