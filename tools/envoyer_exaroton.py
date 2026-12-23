"""Send dist/MugSMP-S3-server.zip to an exaroton server through its API.

Sends only what changed in mods/, config/ and kubejs/, one file at a time. A mod
that is already there with the right size is skipped. For the other files, the
hash of what was last sent is kept on the server (config/mugsmp-envoi.json), so
it works from any computer and is forgotten if the server is reset. After an
interrupted run, progress is also kept in dist/: just start it again. A file
exaroton refuses is reported at the end and does not stop the rest. The world is
never touched. Mods on the server that the pack does not have are listed, and
deleted only after a yes.

A file changed on the server but not in the pack is left alone. With --tout,
every config and script file is sent again, which puts the pack's versions back.

The API token (exaroton.com, account page) is asked for on the keyboard, is not
shown and is not saved anywhere.

Usage:  python tools/envoyer_exaroton.py [--tout]
"""
import getpass, hashlib, json, os, sys, time, urllib.error, urllib.parse, urllib.request, zipfile

API = "https://api.exaroton.com/v1"
PACK = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "dist", "MugSMP-S3-server.zip")
MEMOIRE = "config/mugsmp-envoi.json"  # sur le serveur : empreintes des fichiers deja envoyes


class Refus(Exception):
    pass


def appel(methode, chemin, corps=None, essais=4, type_corps="application/octet-stream", brut=False):
    entetes = {"Authorization": "Bearer " + jeton, "User-Agent": "mugsmp-deploy/1.0"}
    if corps is not None:
        entetes["Content-Type"] = type_corps
    for essai in range(essais):
        try:
            requete = urllib.request.Request(API + chemin, data=corps, headers=entetes, method=methode)
            with urllib.request.urlopen(requete, timeout=900) as r:
                contenu = r.read()
            if brut:
                return contenu
            reponse = json.loads(contenu)
            if not reponse.get("success"):
                raise Refus(reponse.get("error"))
            return reponse.get("data")
        except urllib.error.HTTPError as e:
            if e.code == 404 and methode == "GET":
                return None
            if e.code in (401, 403):
                sys.exit("Acces refuse par exaroton : cle API fausse, ou droits manquants sur ce serveur.")
            if e.code in (400, 404):
                raise Refus(f"{e.code} {e.read(300).decode('utf-8', 'replace')}")
            if e.code < 500 and e.code != 429 or essai == essais - 1:
                sys.exit(f"exaroton a repondu {e.code} pour {chemin}. Relance le script, il reprendra ou il en etait.")
        except (urllib.error.URLError, TimeoutError, ConnectionError) as e:
            if essai == essais - 1:
                sys.exit(f"Connexion perdue ({e}). Relance le script, il reprendra ou il en etait.")
        time.sleep(5 * (essai + 1))


def oui(question):
    return input(question + " (oui/non) ").strip().lower() in ("oui", "o")


def fichier(serveur, genre, chemin):
    return f"/servers/{serveur}/files/{genre}/{urllib.parse.quote(chemin)}/"


dossiers = set()


def creer_dossier(chemin):
    """exaroton ne cree pas les dossiers manquants quand on y ecrit un fichier."""
    if not chemin or chemin in dossiers:
        return
    creer_dossier(chemin.rpartition("/")[0])
    try:
        existe = appel("GET", fichier(sid, "info", chemin)) is not None
    except Refus:
        existe = False
    if not existe:
        appel("PUT", fichier(sid, "data", chemin), b"", type_corps="inode/directory")
    dossiers.add(chemin)


def mods_distants():
    infos = appel("GET", fichier(sid, "info", "mods")) or {}
    return {c["name"]: c.get("size") for c in infos.get("children") or [] if c["name"].endswith(".jar")}


def lire_memoire():
    infos = appel("GET", fichier(sid, "info", "config")) or {}
    if MEMOIRE.rpartition("/")[2] not in {c["name"] for c in infos.get("children") or []}:
        return {}
    try:
        memoire = json.loads(appel("GET", fichier(sid, "data", MEMOIRE), brut=True) or b"{}")
    except (Refus, ValueError):
        return {}
    return memoire if isinstance(memoire, dict) else {}


def ranger_memoire():
    """Copie la memoire sur le serveur. Si ca rate, celle de dist/ reste et servira la prochaine fois."""
    try:
        appel("PUT", fichier(sid, "data", MEMOIRE), json.dumps(envoyes, indent=0, sort_keys=True).encode())
    except (Refus, SystemExit):
        return
    if os.path.isfile(suivi):
        os.remove(suivi)


if not os.path.isfile(PACK):
    sys.exit("Archive absente : lance d'abord  python tools\\build_server_pack.py")
jeton = getpass.getpass("Cle API exaroton (rien ne s'affiche quand tu colles) : ").strip()
serveurs = appel("GET", "/servers/") or []
if not serveurs:
    sys.exit("Aucun serveur sur ce compte.")
for n, s in enumerate(serveurs, 1):
    logiciel = s.get("software") or {}
    print(f"{n}. {s['name']} : {logiciel.get('name', '?')} {logiciel.get('version', '')}")
choix = input("Numero du serveur : ").strip()
if not choix.isdigit() or not 1 <= int(choix) <= len(serveurs):
    sys.exit("Numero inconnu, rien n'a ete envoye.")
cible = serveurs[int(choix) - 1]
sid = cible["id"]
if cible.get("status") not in (0, 7):  # eteint, ou arrete apres un plantage
    sys.exit("Le serveur doit etre eteint. Rien n'a ete envoye.")
logiciel = cible.get("software") or {}
if "neoforge" not in str(logiciel.get("name", "")).lower().replace(" ", "") or "1.21.1" not in str(logiciel.get("version", "")):
    print("Attention : le pack demande NeoForge 1.21.1 (version 21.1.268). A regler sur le site, onglet Logiciel.")

with zipfile.ZipFile(PACK) as z:
    pack = [i for i in z.infolist() if not i.is_dir()]
    distants = mods_distants()
    voulus = {i.filename[5:] for i in pack if i.filename.startswith("mods/")}
    # Suivi local d'un envoi interrompu : efface des que la memoire est rangee sur le serveur.
    suivi = os.path.join(os.path.dirname(PACK), f"envoi-exaroton-{sid}.json")
    envoyes = {}
    if "--tout" not in sys.argv:
        envoyes = lire_memoire()
        if os.path.isfile(suivi):
            with open(suivi, encoding="utf-8") as f:
                envoyes.update(json.load(f))
    empreintes = {i.filename: hashlib.sha256(z.read(i)).hexdigest() for i in pack if not i.filename.startswith("mods/")}

    def en_place(i):
        if i.filename.startswith("mods/"):
            return distants.get(i.filename[5:]) == i.file_size
        return envoyes.get(i.filename) == empreintes[i.filename]

    envoi = [i for i in pack if not en_place(i)]
    en_trop = sorted(set(distants) - voulus)
    total = sum(i.file_size for i in envoi)
    print(f"\n{len(envoi)} fichiers a envoyer ({total / 1e6:.1f} Mo), {len(pack) - len(envoi)} deja en place.")
    if envoi:
        for i in envoi[:15]:
            print("  ", i.filename)
        if len(envoi) > 15:
            print(f"   ... et {len(envoi) - 15} autres")
        print("Les fichiers du meme nom seront remplaces. Le monde n'est pas touche.")
        if not oui(f"Envoyer sur {cible['name']} ?"):
            sys.exit("Rien n'a ete envoye.")
    fait, refuses = 0, []
    try:
        for n, i in enumerate(envoi, 1):
            fait += i.file_size
            try:
                creer_dossier(i.filename.rpartition("/")[0])
                appel("PUT", fichier(sid, "data", i.filename), z.read(i))
            except Refus as e:
                refuses.append(f"{i.filename} : {e}")
                print(f"[{n}/{len(envoi)}] REFUSE  {i.filename}")
                continue
            if i.filename in empreintes:
                envoyes[i.filename] = empreintes[i.filename]
                with open(suivi, "w", encoding="utf-8") as f:
                    json.dump(envoyes, f)
            print(f"[{n}/{len(envoi)}] {fait * 100 // max(total, 1)} %  {i.filename}")
    except KeyboardInterrupt:
        sys.exit("\nArrete. Relance le script, il reprendra ou il en etait.")
    if os.path.isfile(suivi):
        ranger_memoire()

    arrives = mods_distants()
    rates = [i.filename for i in pack if i.filename.startswith("mods/") and arrives.get(i.filename[5:]) != i.file_size]
    if rates:
        sys.exit("Mods mal arrives, relance le script : " + ", ".join(rates))
    if refuses:
        print("\nFichiers refuses par exaroton (tout le reste est passe) :")
        sys.exit("\n".join(refuses))
    print(f"Verifie : les {len(voulus)} mods sont sur le serveur, a la bonne taille.")

if en_trop:
    print("\nMods presents sur le serveur mais absents du pack :")
    for nom in en_trop:
        print("  ", nom)
    if oui("Les supprimer du serveur ?"):
        for nom in en_trop:
            appel("DELETE", fichier(sid, "data", "mods/" + nom))
            print("supprime ", nom)
print("\nTermine.")
