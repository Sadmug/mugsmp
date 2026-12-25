"""Envoie dist/MugSMP-S3-server.zip au serveur, chez DatHost ou exaroton.

N'envoie que ce qui a change dans mods/, config/ et kubejs/, un fichier a la fois.
Un mod deja present a la bonne taille est saute. Pour les autres fichiers,
l'empreinte du dernier envoi est gardee sur le serveur (config/mugsmp-envoi.json) :
ca marche depuis n'importe quel PC. Apres une coupure, il suffit de relancer, la
progression est aussi gardee dans dist/. Un fichier refuse est signale a la fin et
n'arrete pas le reste. Le monde n'est jamais touche. Les mods presents sur le
serveur mais absents du pack sont listes, et supprimes seulement apres un oui.

Un fichier modifie sur le serveur mais pas dans le pack est laisse tel quel. Avec
--tout, tous les fichiers sont renvoyes : les versions du pack reviennent.

Les identifiants sont demandes au clavier et ne sont enregistres nulle part.
DatHost : e-mail et mot de passe du compte. exaroton : cle API du compte.

Usage :  python tools/envoyer_serveur.py [--exaroton] [--tout]
"""
import base64, getpass, hashlib, http.client, json, os, sys, time, urllib.error, urllib.parse, urllib.request, uuid, zipfile

PACK = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "dist", "MugSMP-S3-server.zip")
MEMOIRE = "config/mugsmp-envoi.json"  # sur le serveur : empreintes des fichiers deja envoyes


class Refus(Exception):
    pass


class SansRedirection(urllib.request.HTTPRedirectHandler):
    """Les identifiants ne doivent jamais suivre une redirection vers un autre site."""

    def redirect_request(self, *args):
        return None


OUVREUR = urllib.request.build_opener(SansRedirection)


# L'application (gestion_serveur.py) remplace ces trois fonctions par des fenetres.
def demander(question):
    return input(question + " ").strip()


def oui(question):
    return demander(question + " (oui/non)").lower() in ("oui", "o")


def pause(secondes):
    time.sleep(secondes)


class Hote:
    """Ce que les deux hebergeurs ont en commun."""
    nom = api = ""

    def __init__(self):
        self.entetes = {"User-Agent": "mugsmp-deploy/1.0"}
        self.cible = {}
        self.dossiers = set()

    def appel(self, methode, chemin, corps=None, type_corps="application/octet-stream", essais=4):
        """Rend le contenu brut de la reponse, ou None si un GET ne trouve rien."""
        entetes = dict(self.entetes)
        if corps is not None:
            entetes["Content-Type"] = type_corps
        for essai in range(essais):
            try:
                requete = urllib.request.Request(self.api + chemin, data=corps, headers=entetes, method=methode)
                with OUVREUR.open(requete, timeout=900) as r:
                    return r.read()
            except urllib.error.HTTPError as e:
                if e.code == 404 and methode == "GET":
                    return None
                if e.code in (401, 403):
                    sys.exit(f"Acces refuse par {self.nom} : identifiants faux, ou droits manquants sur ce serveur.")
                if e.code == 507:
                    sys.exit(f"Le disque du serveur est plein chez {self.nom}.")
                if e.code in (400, 404, 409, 413):
                    raise Refus(f"{e.code} {e.read(300).decode('utf-8', 'replace')}")
                if e.code < 500 and e.code != 429 or essai == essais - 1:
                    sys.exit(f"{self.nom} a repondu {e.code} pour {chemin}. Relance le script, il reprendra ou il en etait.")
            except (urllib.error.URLError, TimeoutError, ConnectionError) as e:
                if essai == essais - 1:
                    sys.exit(f"Connexion perdue ({e}). Relance le script, il reprendra ou il en etait.")
            pause(5 * (essai + 1))

    def choisir(self):
        """Demande les identifiants et le serveur. Rien n'est modifie."""
        if not os.path.isfile(PACK):
            sys.exit("Archive absente : lance d'abord  python tools\\build_server_pack.py")
        self.identifier()
        serveurs = self.serveurs()
        if not serveurs:
            sys.exit("Aucun serveur Minecraft sur ce compte.")
        for n, s in enumerate(serveurs, 1):
            print(f"{n}. {s['name']}")
        choix = demander("Numero du serveur :")
        if not choix.isdigit() or not 1 <= int(choix) <= len(serveurs):
            sys.exit("Numero inconnu, rien n'a ete envoye.")
        self.cible = serveurs[int(choix) - 1]
        return self.cible

    def lire_memoire(self):
        if MEMOIRE.rpartition("/")[2] not in self.lister("config"):
            return {}
        try:
            memoire = json.loads(self.lire(MEMOIRE) or b"{}")
        except (Refus, ValueError):
            return {}
        return memoire if isinstance(memoire, dict) else {}

    def envoyer(self, tout=False, confirmer=True, comparer=False):
        """Envoie ce qui a change. Rend la liste des fichiers refuses par l'hebergeur.
        Avec comparer, montre seulement les differences."""
        if not os.path.isfile(PACK):
            sys.exit("Archive du serveur absente : il faut d'abord la construire.")
        if not comparer and self.etat()[0] != "eteint":
            sys.exit("Le serveur doit etre eteint. Rien n'a ete envoye.")
        with zipfile.ZipFile(PACK) as z:
            pack = [i for i in z.infolist() if not i.is_dir()]
            voulus = {i.filename[5:] for i in pack if i.filename.startswith("mods/")}
            # Suivi local d'un envoi interrompu : efface des que la memoire est rangee sur le serveur.
            suivi = os.path.join(os.path.dirname(PACK), f"envoi-{self.nom.lower()}-{self.cible['id']}.json")
            envoyes = {}
            if not tout:
                envoyes = self.lire_memoire()
                if os.path.isfile(suivi):
                    with open(suivi, encoding="utf-8") as f:
                        envoyes.update(json.load(f))
            empreintes = {i.filename: hashlib.sha256(z.read(i)).hexdigest() for i in pack}

            def mod_arrive(i, presents):
                nom = i.filename[5:]
                if nom not in presents:
                    return False
                # Sans taille donnee par l'hebergeur, on se fie a la memoire des envois.
                return presents[nom] == i.file_size if presents[nom] is not None else envoyes.get(i.filename) == empreintes[i.filename]

            distants = {n: t for n, t in self.lister("mods").items() if n.endswith(".jar")}
            envoi = [i for i in pack if not (mod_arrive(i, distants) if i.filename.startswith("mods/")
                                             else envoyes.get(i.filename) == empreintes[i.filename])]
            en_trop = sorted(set(distants) - voulus)
            total = sum(i.file_size for i in envoi)
            print(f"\n{len(envoi)} fichiers a envoyer ({total / 1e6:.1f} Mo), {len(pack) - len(envoi)} deja en place.")
            if envoi:
                for i in envoi[:15]:
                    print("  ", i.filename)
                if len(envoi) > 15:
                    print(f"   ... et {len(envoi) - 15} autres")
            if comparer:
                print("Mods en trop sur le serveur :", ", ".join(en_trop) or "aucun")
                return []
            if envoi:
                print("Les fichiers du meme nom seront remplaces. Le monde n'est pas touche.")
                if confirmer and not oui(f"Envoyer sur {self.cible['name']} ?"):
                    sys.exit("Rien n'a ete envoye.")
            fait, refuses = 0, []
            try:
                for n, i in enumerate(envoi, 1):
                    fait += i.file_size
                    try:
                        self.ecrire(i.filename, z.read(i))
                    except Refus as e:
                        refuses.append(f"{i.filename} : {e}")
                        print(f"[{n}/{len(envoi)}] REFUSE  {i.filename}")
                        continue
                    envoyes[i.filename] = empreintes[i.filename]
                    with open(suivi, "w", encoding="utf-8") as f:
                        json.dump(envoyes, f)
                    print(f"[{n}/{len(envoi)}] {fait * 100 // max(total, 1)} %  {i.filename}", flush=True)
            except KeyboardInterrupt:
                sys.exit("\nArrete. Relance le script, il reprendra ou il en etait.")
            if os.path.isfile(suivi):
                try:  # si ca rate, le suivi de dist/ reste et servira la prochaine fois
                    self.ecrire(MEMOIRE, json.dumps(envoyes, indent=0, sort_keys=True).encode())
                    os.remove(suivi)
                except (Refus, SystemExit):
                    pass

            arrives = self.lister("mods")
            rates = [i.filename for i in pack if i.filename.startswith("mods/") and not mod_arrive(i, arrives)
                     and not any(r.startswith(i.filename + " : ") for r in refuses)]
            if rates:
                sys.exit("Mods mal arrives, relance le script : " + ", ".join(rates))
            if refuses:
                print(f"\nFichiers refuses par {self.nom} (tout le reste est passe) :")
                print("\n".join(refuses))
            else:
                print(f"Verifie : les {len(voulus)} mods sont sur le serveur.")

        if en_trop:
            print("\nMods presents sur le serveur mais absents du pack :")
            for nom in en_trop:
                print("  ", nom)
            if oui(f"Supprimer du serveur ces {len(en_trop)} mods absents du pack ?\n" + "\n".join(en_trop[:15]) + ("\n..." if len(en_trop) > 15 else "") + "\n"):
                for nom in en_trop:
                    self.supprimer("mods/" + nom)
                    print("supprime ", nom)
        return refuses


class Exaroton(Hote):
    nom, api = "exaroton", "https://api.exaroton.com/v1"

    def json(self, methode, chemin, *args, **kw):
        contenu = self.appel(methode, chemin, *args, **kw)
        if contenu is None:
            return None
        reponse = json.loads(contenu)
        if not reponse.get("success"):
            raise Refus(reponse.get("error"))
        return reponse.get("data")

    def identifier(self):
        self.entetes["Authorization"] = "Bearer " + getpass.getpass("Cle API exaroton (rien ne s'affiche quand tu colles) : ").strip()

    def serveurs(self):
        return self.json("GET", "/servers/") or []

    def etat(self):
        s = self.json("GET", f"/servers/{self.cible['id']}/") or {}
        etat = {0: "eteint", 7: "eteint", 1: "allume"}.get(s.get("status"), "autre")  # 7 : arrete apres un plantage
        return etat, (s.get("players") or {}).get("count") or 0

    def fichier(self, genre, chemin):
        return f"/servers/{self.cible['id']}/files/{genre}/{urllib.parse.quote(chemin)}/"

    def lister(self, dossier):
        infos = self.json("GET", self.fichier("info", dossier)) or {}
        return {c["name"]: c.get("size") for c in infos.get("children") or []}

    def lire(self, chemin):
        return self.appel("GET", self.fichier("data", chemin))

    def creer_dossier(self, chemin):
        """exaroton ne cree pas les dossiers manquants quand on y ecrit un fichier."""
        if not chemin or chemin in self.dossiers:
            return
        self.creer_dossier(chemin.rpartition("/")[0])
        try:
            existe = self.json("GET", self.fichier("info", chemin)) is not None
        except Refus:
            existe = False
        if not existe:
            self.json("PUT", self.fichier("data", chemin), b"", type_corps="inode/directory")
        self.dossiers.add(chemin)

    def ecrire(self, chemin, contenu):
        self.creer_dossier(chemin.rpartition("/")[0])
        self.json("PUT", self.fichier("data", chemin), contenu)

    def supprimer(self, chemin):
        self.json("DELETE", self.fichier("data", chemin))

    def commande(self, texte):
        self.json("POST", f"/servers/{self.cible['id']}/command/", json.dumps({"command": texte}).encode(), type_corps="application/json")

    def arreter(self):
        self.json("GET", f"/servers/{self.cible['id']}/stop/")

    def allumer(self):
        self.json("GET", f"/servers/{self.cible['id']}/start/")


class DatHost(Hote):
    nom, api = "DatHost", "https://dathost.net/api/0.1"
    LIMITE = 100_000_000  # DatHost refuse les fichiers de plus de 100 Mo hors FTP

    def identifier(self):
        email = demander("E-mail du compte DatHost :")
        mot = getpass.getpass("Mot de passe DatHost (rien ne s'affiche) : ")
        self.connecter(email, mot, demander("E-mail du proprietaire du serveur (vide si c'est ton compte) :"))

    def connecter(self, email, mot, proprio=""):
        self.entetes["Authorization"] = "Basic " + base64.b64encode(f"{email}:{mot}".encode()).decode()
        if proprio:
            self.entetes["Account-Email"] = proprio

    def serveurs(self):
        return [s for s in json.loads(self.appel("GET", "/game-servers") or b"[]") if "minecraft" in str(s.get("game", "")).lower()]

    def chemin(self, fin=""):
        return f"/game-servers/{self.cible['id']}{fin}"

    def etat(self):
        s = json.loads(self.appel("GET", self.chemin()) or b"{}")
        if not s or s.get("booting"):
            return "autre", 0
        return "allume" if s.get("on") else "eteint", s.get("players_online") or 0

    def lister(self, dossier):
        q = urllib.parse.urlencode({"path": dossier, "max_depth": 1})
        try:
            contenu = self.appel("GET", self.chemin("/files?" + q))
        except Refus:
            contenu = None
        sortie = {}
        for f in json.loads(contenu or b"[]"):
            if f["path"].endswith("/"):
                continue
            taille = str(f.get("size") if f.get("size") is not None else "")
            sortie[f["path"].rpartition("/")[2]] = int(taille) if taille.isdigit() else None
        return sortie

    def lire(self, chemin):
        return self.appel("GET", self.chemin("/files/" + urllib.parse.quote(chemin)))

    def poster(self, fin, champs):
        self.appel("POST", self.chemin(fin), urllib.parse.urlencode(champs).encode(), type_corps="application/x-www-form-urlencoded")

    def ecrire(self, chemin, contenu):
        if len(contenu) >= self.LIMITE:
            raise Refus("plus de 100 Mo, a deposer par FTP dans " + chemin.rpartition("/")[0])
        borne = uuid.uuid4().hex
        corps = (f'--{borne}\r\nContent-Disposition: form-data; name="file"; filename="fichier"\r\n'
                 "Content-Type: application/octet-stream\r\n\r\n").encode() + contenu + f"\r\n--{borne}--\r\n".encode()
        url = self.chemin("/files/" + urllib.parse.quote(chemin))
        try:
            self.appel("POST", url, corps, type_corps="multipart/form-data; boundary=" + borne)
        except Refus:
            # Peut-etre un dossier manquant : on le cree, puis un seul nouvel essai.
            morceaux = chemin.split("/")[:-1]
            for n in range(1, len(morceaux) + 1):
                dossier = "/".join(morceaux[:n])
                if dossier not in self.dossiers:
                    try:
                        self.poster("/files/" + urllib.parse.quote(dossier) + "/", {})
                    except Refus:
                        pass  # il existe deja
                    self.dossiers.add(dossier)
            self.appel("POST", url, corps, type_corps="multipart/form-data; boundary=" + borne)

    def supprimer(self, chemin):
        self.appel("DELETE", self.chemin("/files/" + urllib.parse.quote(chemin)))

    def commande(self, texte):
        self.poster("/console", {"line": texte})

    def arreter(self):
        self.commande("save-all")
        pause(15)
        self.poster("/stop", {})

    def allumer(self):
        self.poster("/start", {})

    def console(self, lignes=300):
        reponse = json.loads(self.appel("GET", self.chemin(f"/console?max_lines={lignes}"), essais=1) or b"{}")
        return (reponse.get("lines") or []) if isinstance(reponse, dict) else reponse

    def telecharger(self, chemin, sortie):
        """Copie un fichier du serveur sur le PC. Un dossier arrive sous forme de zip."""
        requete = urllib.request.Request(self.api + self.chemin("/files/" + urllib.parse.quote(chemin)), headers=self.entetes)
        partiel, recu, dit = sortie + ".part", 0, 0
        try:
            with OUVREUR.open(requete, timeout=900) as r, open(partiel, "wb") as f:
                while bloc := r.read(1 << 20):
                    f.write(bloc)
                    recu += len(bloc)
                    if recu - dit >= 50_000_000:
                        dit = recu
                        print(f"   {recu / 1e6:.0f} Mo recus", flush=True)
                attendu = r.headers.get("Content-Length")
            if attendu and int(attendu) != recu:
                sys.exit("Telechargement incomplet, reessaie.")
            os.replace(partiel, sortie)
        except (OSError, http.client.HTTPException) as e:
            sys.exit(f"Telechargement impossible : {e}")
        finally:
            if os.path.isfile(partiel):
                os.remove(partiel)


def hote(exaroton=False):
    return Exaroton() if exaroton else DatHost()


if __name__ == "__main__":
    h = hote("--exaroton" in sys.argv)
    h.choisir()
    if h.envoyer("--tout" in sys.argv):
        sys.exit(1)
    print("\nTermine.")
