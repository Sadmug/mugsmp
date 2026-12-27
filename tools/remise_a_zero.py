"""Remet tous les joueurs du serveur a zero, sans toucher a la carte.

S'utilise depuis « Gestion du serveur.bat », onglet Joueurs. Le serveur doit etre
eteint. Chaque fichier est copie sur le PC avant d'etre efface.
"""
import gzip, json, urllib.parse, uuid
from pathlib import Path

import envoyer_serveur as srv

# Dossiers du monde qui ne contiennent que des donnees de joueurs.
DOSSIERS = ["playerdata", "stats", "advancements", "ftbquests", "ftbessentials/playerdata", "effortlessbuilding",
            "deaths", "data/lootr"]
EQUIPES = ["ftbteams/player", "ftbteams/party"]
FICHIERS = ["data/starterkit/tracking.json", "data/puffish_skills.dat", "data/book_progressions.dat",
            "data/modonomicon_book_states.dat", "data/numismatics_bank.dat", "data/numismatics_treasury.dat"]
# Etats de nos scripts : argent et paris des joueurs, puis avancee de la saison.
ETATS = "kubejs/config/mugsmp-{}.json"
JOUEURS = ["dus", "riches", "primes", "duels"]
SAISON = ["etat", "uniques", "exploits", "geants", "contrats", "journal", "travaux", "ventes", "ouverture"]


def arbre(h, dossier):
    """Tous les fichiers d'un dossier du serveur, sous-dossiers compris."""
    q = urllib.parse.urlencode({"path": dossier, "max_depth": 6})
    try:
        contenu = h.appel("GET", h.chemin("/files?" + q))
    except srv.Refus as e:
        if h.lister(dossier):
            raise SystemExit(f"Lecture impossible de {dossier} : {e}. Rien n'a ete efface.")
        return []
    noms = [f["path"].lstrip("/") for f in json.loads(contenu or b"[]") if not f["path"].endswith("/")]
    return sorted(n if n.startswith(dossier + "/") else f"{dossier}/{n}" for n in noms)


def existants(h, chemins):
    """Garde seulement les chemins presents sur le serveur."""
    vus = {}
    for c in chemins:
        d = c.rpartition("/")[0]
        if d not in vus:
            vus[d] = h.lister(d)
    return [c for c in chemins if c.rpartition("/")[2] in vus[c.rpartition("/")[0]]]


def avec_copies(noms):
    return [c for n in noms for c in (ETATS.format(n), ETATS.format(n + "-copie"))]


def nettoyer_etat(contenu, garder):
    """Dans la guilde et l'arene du samedi, l'installation du lobby reste, les joueurs partent."""
    lu = json.loads(contenu)
    etat = json.loads(lu["donnees"])
    lu["donnees"] = json.dumps({c: v for c, v in etat.items() if c in garder}, ensure_ascii=False)
    return json.dumps(lu, ensure_ascii=False).encode()


def remettre(h, monde, sauvegarde):
    """Rend le nombre de joueurs remis a zero."""
    if h.etat()[0] != "eteint":
        raise SystemExit("Le serveur doit etre eteint. Rien n'a ete efface.")
    print("Lecture des donnees des joueurs...")
    a_effacer = [c for d in DOSSIERS for c in arbre(h, f"{monde}/{d}")]
    ids = {Path(c).stem for c in a_effacer if c.startswith(f"{monde}/playerdata/") and c.endswith(".dat")}
    if not ids:
        raise SystemExit(f"Aucun joueur trouve dans {monde}/playerdata. Rien n'a ete efface.")
    a_effacer += existants(h, [f"{monde}/{f}" for f in FICHIERS] + avec_copies(JOUEURS))

    # Equipes et terrains proteges : les garder protege le lobby.
    equipes = [c for d in EQUIPES for c in arbre(h, f"{monde}/{d}")]
    noms = {Path(c).stem for c in equipes}
    terrains = [c for c in arbre(h, f"{monde}/ftbchunks") if Path(c).stem in noms]
    garder = srv.oui(f"{len(ids)} joueur(s) trouve(s).\n\nGarder les equipes et les terrains proteges (claims) ?\n\n"
                     "Oui : le lobby reste protege s'il a ete protege par l'un de vous.\n"
                     "Non : toutes les protections posees par des joueurs disparaissent.")
    if not garder:
        a_effacer += equipes + terrains
    saison = srv.oui("Remettre aussi la SAISON a zero ?\n\nPalier 1, boss vaincus, yeux et armes uniques deja sortis, exploits, "
                     "contrat, journal, grands travaux et prix de vente.\n\nLe mur de la guilde et l'arene du samedi restent en place.")
    if saison:
        a_effacer += existants(h, avec_copies(SAISON))
    a_changer = {c: garde for n, garde in (("guilde", ("murs", "personnages")), ("samedi", ("arene",)))
                 if n == "guilde" or saison for c in existants(h, avec_copies([n]))}

    print(f"\nCopie de {len(a_effacer) + len(a_changer)} fichiers sur ce PC...")
    copies = {}
    for c in a_effacer + list(a_changer):
        contenu = h.lire(c)
        if contenu is None:
            raise SystemExit(f"Copie impossible : {c}. Rien n'a ete efface.")
        sortie = Path(sauvegarde) / c
        sortie.parent.mkdir(parents=True, exist_ok=True)
        sortie.write_bytes(contenu)
        copies[c] = contenu
    nouveaux = {c: nettoyer_etat(copies[c], garde) for c, garde in a_changer.items()}
    print("Copie gardee dans", sauvegarde)

    # Ce que l'outil ne connait pas est signale, jamais efface.
    for nom, taille in h.lister(f"{monde}/data").items():
        chemin = f"{monde}/data/{nom}"
        if chemin in copies or (taille or 0) > 5_000_000:
            continue
        brut = h.lire(chemin) or b""
        try:
            brut = gzip.decompress(brut)
        except (OSError, EOFError):
            pass
        if any(i.encode() in brut or uuid.UUID(i).bytes in brut for i in ids if len(i) == 36):
            print("   parle d'un joueur, laisse en place :", chemin)

    if not srv.oui(f"EFFACER les donnees de {len(ids)} joueur(s) ?\n\nInventaires, coffres de l'Ender, argent, quetes, niveaux, "
                   f"competences, homes et statistiques.\nEquipes et terrains : {'gardes' if garder else 'effaces'}.\n"
                   f"Saison : {'remise a zero' if saison else 'gardee'}.\n\nLa carte, les droits d'admin, la liste blanche, les skins "
                   f"et les mots de passe ne bougent pas.\n\nUne copie est dans :\n{sauvegarde}"):
        raise SystemExit("Annule, rien n'a ete efface.")
    if h.etat()[0] != "eteint":
        raise SystemExit("Le serveur a ete rallume entre-temps. Rien n'a ete efface.")
    for c, contenu in nouveaux.items():
        h.ecrire(c, contenu)
    for n, c in enumerate(a_effacer, 1):
        h.supprimer(c)
        if n % 20 == 0 or n == len(a_effacer):
            print(f"[{n}/{len(a_effacer)}] efface", flush=True)
    restes = [c for c in arbre(h, f"{monde}/playerdata") if c in copies]
    if restes:
        raise SystemExit(f"{len(restes)} fichiers sont encore la, relance l'operation : {restes[0]}")
    print(f"\n{len(ids)} joueur(s) remis a zero.")
    return len(ids)
