"""Publie le pack : tests, archives, serveur, puis GitHub.

Dans l'ordre :
  1. verifie la branche main et recalcule l'index avec packwiz
  2. lance les tests, verifie qu'aucun mod n'en casse un autre et refait les archives
  3. montre les changements et demande le message du commit
  4. previent les joueurs, puis eteint le serveur
  5. envoie au serveur ce qui a change
  6. pousse sur GitHub, seulement si l'envoi a reussi
  7. rallume le serveur s'il etait allume

Les joueurs recoivent la mise a jour au push. Un arret avant l'etape 6 ne change
donc rien chez eux : corriger, puis relancer, l'envoi reprend ou il en etait.

Usage :  python tools/publier.py [--verifier] [--delai MINUTES] [--instance NOM] [--exaroton]
  --verifier   s'arrete apres l'etape 2 : rien n'est envoye ni commit
  --delai      minutes d'attente avant l'arret (10 par defaut, 0 si personne ne joue)
  --instance   instance Prism ou trouver les mods (MugSMP-S3-test par defaut)
  --exaroton   vise le serveur exaroton au lieu de DatHost
  --recuperer  prend les changements de GitHub sans toucher aux tiens, puis s'arrete
"""
import argparse, hashlib, os, shutil, subprocess, sys, time, tomllib, urllib.request
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import envoyer_serveur as srv

ROOT = Path(__file__).resolve().parent.parent
MRPACK = "MugSMP-S3-test.mrpack"
RECREES = (MRPACK, "index.toml", "pack.toml")  # fichiers que l'outil sait refaire
PACK_URL = "https://raw.githubusercontent.com/Sadmug/mugsmp/main/pack.toml"
SANS_FENETRE = 0  # mis par l'application, pour ne pas ouvrir de console
RAPPELS = (30, 20, 10, 5, 2, 1)  # minutes restantes auxquelles on previent


def titre(texte):
    print(f"\n=== {texte}", flush=True)


def git(*args):
    r = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8",
                       creationflags=SANS_FENETRE)
    if r.returncode:
        sys.exit(f"git {args[0]} a echoue :\n{r.stderr.strip()}")
    return r.stdout.strip()


def lancer(commandes):
    """Lance les commandes en meme temps, puis montre la fin de chacune."""
    env = {**os.environ, "PYTHONUTF8": "1"}
    lances = [(nom, subprocess.Popen(c, cwd=ROOT, env=env, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE,
                                     stderr=subprocess.STDOUT, text=True, encoding="utf-8", errors="replace",
                                     creationflags=SANS_FENETRE))
              for nom, c in commandes]
    rates = []
    for nom, p in lances:
        lignes = p.communicate()[0].strip().splitlines()
        print(f"{'ECHEC' if p.returncode else 'ok':5}  {nom}")
        for ligne in lignes[-20:] if p.returncode else lignes[-1:]:
            print("       " + ligne)
        if p.returncode:
            rates.append(nom)
    if rates:
        sys.exit("\nArret : " + ", ".join(rates) + ". Rien n'a ete publie.")


def verifier_depot():
    if git("branch", "--show-current") != "main":
        sys.exit("Il faut etre sur la branche main.")
    git("fetch", "origin", "main")
    if git("rev-list", "--count", "HEAD..origin/main") != "0":
        sys.exit("GitHub a des changements que tu n'as pas. "
                 "Clique d'abord sur « Récupérer le travail de l'autre », ou lance : python tools/publier.py --recuperer")


def sans_empreinte(texte):
    """pack.toml sans l'empreinte de l'index, qui change a chaque fois."""
    return [ligne for ligne in texte.splitlines() if not ligne.startswith("hash = ")]


def recuperer(instance="MugSMP-S3-test"):
    """Prend les commits de GitHub sans perdre les changements locaux, ni rien committer.

    Les fichiers de RECREES changent des deux cotes a chaque fois : ils sont refaits.
    Un autre fichier modifie des deux cotes arrete tout avant la moindre ecriture.
    """
    if git("branch", "--show-current") != "main":
        sys.exit("Il faut etre sur la branche main.")
    git("fetch", "origin", "main")
    if git("rev-list", "--count", "HEAD..origin/main") == "0":
        print("Rien de nouveau sur GitHub.")
        return
    if git("rev-list", "--count", "origin/main..HEAD") != "0":
        sys.exit("Tu as un commit pas encore envoye, et GitHub en a d'autres. Rien n'a ete touche : il faut les fusionner a la main.")

    def noms(*args):
        return {n for n in git(*args, "-z").split("\0") if n}

    ici = noms("diff", "--name-only", "--no-renames", "HEAD") | noms("ls-files", "--others", "--exclude-standard")
    github = noms("diff", "--name-only", "--no-renames", "HEAD", "origin/main")
    minuscules = {n.lower() for n in github}
    communs = sorted(n for n in ici if n.lower() in minuscules and n not in RECREES)
    mien = (ROOT / "pack.toml").read_text(encoding="utf-8") if (ROOT / "pack.toml").is_file() else ""
    avant, autre = git("show", "HEAD:pack.toml"), git("show", "origin/main:pack.toml")
    pack_change = sans_empreinte(mien) != sans_empreinte(avant)
    if pack_change and sans_empreinte(autre) != sans_empreinte(avant) and sans_empreinte(autre) != sans_empreinte(mien):
        communs.append("pack.toml (version du pack, du jeu ou de NeoForge)")
    if communs:
        sys.exit("Vous avez modifie tous les deux :\n  " + "\n  ".join(communs[:15])
                 + ("\n  ..." if len(communs) > 15 else "")
                 + "\n\nRien n'a ete touche. Mettez-vous d'accord sur la version a garder.")

    print("Nouveau sur GitHub :\n" + git("log", "--format=  %an : %s", "HEAD..origin/main"))
    a_moi = [n for n in RECREES if n in ici]
    copies = {n: (ROOT / n).read_bytes() for n in a_moi if (ROOT / n).is_file()}
    try:
        if a_moi:
            git("restore", "--staged", "--worktree", "--source=HEAD", "--", *a_moi)
        git("merge", "--ff-only", "origin/main")
    except BaseException:
        for nom, contenu in copies.items():
            (ROOT / nom).write_bytes(contenu)
        print("Tes fichiers ont ete remis comme avant.")
        raise
    if pack_change:
        (ROOT / "pack.toml").write_bytes(copies["pack.toml"])
    if not ici:
        print("Recupere. Tu n'avais aucun changement de ton cote.")
        return
    try:
        refaire_index()
        completer_cache(instance)
        lancer([("archive des joueurs", [sys.executable, "tools/build_client_pack.py", instance])])
    except (SystemExit, OSError) as e:
        sys.exit(f"{e}\nLe travail de l'autre est bien recupere et le tien est garde, "
                 "mais l'index ou le .mrpack n'a pas pu etre refait. « Vérifier sans rien envoyer » les refera.")
    print("Recupere. Tes changements sont toujours la, et rien n'est commit.")


def normaliser_fins_de_ligne():
    """Git publie ces fichiers en LF : l'index doit être calculé sur les mêmes octets, sinon l'installateur les refuse."""
    for ligne in git("-c", "core.quotepath=off", "ls-files", "--eol", "-co", "--exclude-standard").splitlines():
        infos, _, nom = ligne.partition("\t")
        fichier = ROOT / nom
        if ("w/crlf" in infos or "w/mixed" in infos) and "eol=lf" in infos \
                and fichier.suffix != ".bat" and fichier.is_file():
            fichier.write_bytes(fichier.read_bytes().replace(b"\r\n", b"\n"))
            print(f"  fins de ligne corrigées : {nom}")


def refaire_index():
    normaliser_fins_de_ligne()
    packwiz = shutil.which("packwiz") or Path.home() / "packwiz" / "packwiz.exe"
    if not Path(packwiz).is_file():
        sys.exit("packwiz introuvable : https://packwiz.infra.link/installation/")
    lancer([("index packwiz", [str(packwiz), "refresh"])])


def completer_cache(instance):
    """Telecharge les fichiers que ni Prism ni dist/server-cache n'ont encore."""
    jeu = Path(os.environ.get("APPDATA", "")) / "PrismLauncher/instances" / instance / "minecraft"
    cache = ROOT / "dist/server-cache"
    a_la_main = []
    for dossier in ("mods", "resourcepacks"):
        for fiche in sorted((ROOT / dossier).glob("*.pw.toml")):
            meta = tomllib.loads(fiche.read_text(encoding="utf-8"))
            nom, dl = meta["filename"], meta["download"]
            if Path(nom).name != nom:
                sys.exit(f"Nom de fichier inattendu dans {fiche.name} : {nom}")
            if any(p.is_file() and hashlib.new(dl["hash-format"], p.read_bytes()).hexdigest() == dl["hash"]
                   for p in (jeu / dossier / nom, cache / nom)):
                continue
            if not dl.get("url"):
                a_la_main.append(nom)
                continue
            print("telecharge", nom, flush=True)
            requete = urllib.request.Request(dl["url"], headers={"User-Agent": "mugsmp-publier/1.0"})
            with urllib.request.urlopen(requete, timeout=300) as r:
                contenu = r.read()
            if hashlib.new(dl["hash-format"], contenu).hexdigest() != dl["hash"]:
                sys.exit(f"Empreinte incorrecte pour {nom}.")
            cache.mkdir(parents=True, exist_ok=True)
            (cache / nom).write_bytes(contenu)
    if a_la_main:
        sys.exit("A telecharger sur CurseForge et a mettre dans dist/server-cache : " + ", ".join(a_la_main))


def tester():
    lancer([(p.name, ["node", str(p)]) for p in sorted((ROOT / "tools").glob("test_*.js"))])


def archives(instance):
    lancer([("archive des joueurs", [sys.executable, "tools/build_client_pack.py", instance]),
            ("archive du serveur", [sys.executable, "tools/build_server_pack.py", "--no-download", instance])])


def changements():
    """Le .mrpack change a chaque construction : seul, il ne compte pas."""
    lignes = git("-c", "core.quotepath=false", "status", "--porcelain", "--untracked-files=all").splitlines()
    if lignes and all(ligne.endswith(MRPACK) for ligne in lignes):
        git("checkout", "--", MRPACK)
        return []
    return lignes


def committer():
    lignes = changements()
    if not lignes:
        print("Aucun fichier modifie.")
        return
    print("\n".join(lignes[:40]))
    if len(lignes) > 40:
        print(f"... et {len(lignes) - 40} autres")
    message = srv.demander("Message du commit (vide pour tout arreter) :")
    if not message:
        sys.exit("Arrete. Rien n'a ete publie.")
    git("add", "-A")
    git("commit", "-m", message)


def dire(h, texte):
    try:
        h.commande("say " + texte)
        print("annonce :", texte, flush=True)
    except srv.Refus as e:
        print("annonce refusee :", e)


def attendre(h, voulu, minutes):
    fin = time.monotonic() + minutes * 60
    while time.monotonic() < fin:
        if h.etat()[0] == voulu:
            return True
        srv.pause(5)
    print(f"Toujours pas {voulu} apres {minutes} minutes.")
    return False


def eteindre(h, minutes, raison="Mise à jour du pack", suite="puis relancez votre jeu"):
    for reste in range(minutes, 0, -1):
        if h.etat()[0] != "allume":
            break
        if reste == minutes or reste in RAPPELS:
            dire(h, f"{raison} dans {reste} minute{'s' if reste > 1 else ''}. Mettez-vous à l'abri, {suite}.")
        srv.pause(60)
    if h.etat()[0] == "allume":
        dire(h, f"{raison} : le serveur s'arrête. Mettez-vous à l'abri, {suite}.")
        srv.pause(5)
        h.arreter()
    if not attendre(h, "eteint", 10):
        sys.exit("Rien n'a ete envoye.")


def attendre_github():
    """GitHub sert l'ancienne version quelques minutes : on attend que les joueurs voient la nouvelle."""
    voulu = (ROOT / "pack.toml").read_bytes()
    for _ in range(24):
        try:
            requete = urllib.request.Request(PACK_URL, headers={"User-Agent": "mugsmp-publier/1.0"})
            with urllib.request.urlopen(requete, timeout=30) as r:
                if r.read() == voulu:
                    print("La nouvelle version est visible par les joueurs.")
                    return
        except OSError:
            pass
        srv.pause(15)
    print("Attention : la nouvelle version n'est pas encore visible sur GitHub. Verifie que le depot est public.")


def main():
    options = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    options.add_argument("--verifier", action="store_true")
    options.add_argument("--delai", type=int, default=10)
    options.add_argument("--instance", default="MugSMP-S3-test")
    options.add_argument("--exaroton", action="store_true")
    options.add_argument("--recuperer", action="store_true")
    o = options.parse_args()
    if o.recuperer:
        recuperer(o.instance)
        return
    if not 0 <= o.delai <= 60:
        sys.exit("Le delai doit etre entre 0 et 60 minutes.")
    publier(o)


def publier(o, h=None):
    """h : serveur deja choisi, sinon il est demande."""

    titre("Depot et index")
    verifier_depot()
    refaire_index()
    titre("Tests")
    tester()
    titre("Archives (environ une minute)")
    completer_cache(o.instance)
    lancer([("mods entre eux", [sys.executable, "tools/verifier_mods.py", "--instance", o.instance])])
    archives(o.instance)
    if o.verifier:
        changements()
        print("\nTout est bon. Rien n'a ete publie.")
        return

    titre("Commit")
    committer()

    titre("Serveur")
    if not h:
        h = srv.hote(o.exaroton)
        h.choisir()
    cible = h.cible
    etat, joueurs = h.etat()
    allume = etat == "allume"
    if etat == "autre":
        sys.exit("Le serveur est en train de demarrer ou de s'arreter. Attends, puis relance.")
    delai = o.delai if joueurs else 0
    if allume:
        quand = f"dans {delai} minutes" if delai else "tout de suite"
        question = f"{joueurs} joueur(s) connecte(s). Eteindre {cible['name']} {quand}, le mettre a jour, le rallumer et pousser sur GitHub ?"
    else:
        question = f"Mettre a jour {cible['name']} et pousser sur GitHub ?"
    if not srv.oui(question):
        sys.exit("Arrete. Rien n'a ete envoye.")
    if allume:
        eteindre(h, delai)
    refuses = h.envoyer(confirmer=False)
    if refuses and not srv.oui("Des fichiers ont ete refuses. Pousser quand meme sur GitHub ?"):
        sys.exit("GitHub n'a pas change. Le serveur est eteint et deja a jour en partie.")

    titre("GitHub")
    if git("rev-list", "--count", "origin/main..HEAD") == "0":
        print("Rien a pousser.")
    else:
        try:
            git("push", "origin", "main")
        except SystemExit as e:
            sys.exit(f"{e}\nLe serveur est a jour, mais PAS GitHub, et il reste eteint. Reessaie : git push origin main")
        print("Pousse sur main.")
        attendre_github()

    if allume:
        titre("Redemarrage")
        h.allumer()
        if attendre(h, "allume", 15):
            print("Le serveur est de nouveau en ligne.")
    print("\nTermine.")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        sys.exit("\nArrete. Rien de plus n'est envoye. Verifie si le serveur est allume.")
