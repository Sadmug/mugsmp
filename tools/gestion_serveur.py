"""Application pour gerer le serveur DatHost du modpack.

Lancer « Gestion du serveur.bat » dans ce dossier, ou :  python tools/gestion_serveur.py

Le mot de passe reste en memoire : il n'est jamais ecrit sur le disque. Seuls
l'e-mail et le serveur choisi sont retenus, dans dist/gestion.json.
"""
import argparse, ctypes, json, os, queue, re, sys, threading, time, tkinter as tk, webbrowser, zipfile
from pathlib import Path
from tkinter import messagebox, simpledialog, ttk

sys.path.insert(0, str(Path(__file__).resolve().parent))
import envoyer_serveur as srv
import publier as pub
import remise_a_zero

ROOT = pub.ROOT
DIST = ROOT / "dist"
PROJET = (ROOT / ".git").exists()  # faux quand l'app a ete envoyee seule, dans un zip
MEMOIRE = DIST / "gestion.json"
OUBLI = "https://dathost.com/forgot-password"
PANNEAU = "https://dathost.com/control-panel"

FOND, CARTE, CHAMP, TEXTE, DOUX, ACCENT = "#1f1b18", "#2b2521", "#171412", "#f1e9e0", "#b3a596", "#e0a458"
VERT, ROUGE, ORANGE = "#7fc97a", "#e5736b", "#e0a458"

# (cle de server.properties, explication, valeur conseillee ou None, choix)
REGLAGES = [
    ("motd", "Texte dans la liste des serveurs", None, None),
    ("max-players", "Places", None, None),
    ("difficulty", "Difficulté", "normal", ("peaceful", "easy", "normal", "hard")),
    ("view-distance", "Distance d'affichage (chunks)", "8", None),
    ("simulation-distance", "Distance de simulation (chunks)", "5", None),
    ("online-mode", "Comptes officiels obligatoires", "false", ("true", "false")),
    ("white-list", "Liste blanche active", None, ("true", "false")),
    ("allow-flight", "Vol autorisé (mods)", "true", ("true", "false")),
    ("spawn-protection", "Protection du spawn (blocs)", "0", None),
    ("max-tick-time", "Délai avant arrêt forcé (ms)", "180000", None),
]


def lire_reglages(texte):
    return dict(ligne.split("=", 1) for ligne in texte.splitlines() if "=" in ligne and not ligne.lstrip().startswith("#"))


def changer_reglages(texte, nouveaux):
    """Remplace seulement les cles donnees : le reste du fichier ne bouge pas."""
    reste, lignes = dict(nouveaux), []
    for ligne in texte.splitlines():
        cle = ligne.split("=", 1)[0]
        lignes.append(f"{cle}={reste.pop(cle)}" if "=" in ligne and cle in reste else ligne)
    return "\n".join(lignes + [f"{c}={v}" for c, v in reste.items()]) + "\n"


class App(tk.Tk):
    def __init__(self):
        super().__init__()
        self.title("MugSMP : gestion du serveur")
        self.geometry("1020x760")
        self.minsize(860, 640)
        self.configure(bg=FOND)
        self.h = None
        self.file = queue.Queue()  # ce que les autres fils demandent a la fenetre
        self.travail = None        # fil de l'operation en cours
        self.annule = threading.Event()
        self.reveil = threading.Event()
        self.etat, self.joueurs = "autre", 0
        self.console_vue = None
        self.props = None
        self.style()
        try:
            self.icone = tk.PhotoImage(file=str(ROOT / "icon.png"))
            self.iconphoto(True, self.icone)
        except tk.TclError:
            pass
        self.brancher()
        self.ecran_connexion()
        self.protocol("WM_DELETE_WINDOW", self.fermer)
        self.after(80, self.vider)

    # --- apparence -------------------------------------------------------
    def style(self):
        s = ttk.Style(self)
        s.theme_use("clam")
        self.option_add("*TCombobox*Listbox.font", ("Segoe UI", 10))
        self.option_add("*TEntry.font", ("Segoe UI", 10))
        self.option_add("*TCombobox*Listbox.background", CHAMP)
        self.option_add("*TCombobox*Listbox.foreground", TEXTE)
        s.configure(".", background=FOND, foreground=TEXTE, fieldbackground=CHAMP, font=("Segoe UI", 10),
                    bordercolor="#443a33", lightcolor="#443a33", darkcolor="#443a33", troughcolor=CHAMP, insertcolor=TEXTE)
        s.configure("TButton", background="#3b332d", padding=(12, 7), borderwidth=1)
        s.map("TButton", background=[("disabled", "#2a2522"), ("active", "#4d4239")], foreground=[("disabled", "#75695e")])
        s.configure("Fort.TButton", background=ACCENT, foreground="#231a10", font=("Segoe UI Semibold", 10))
        s.map("Fort.TButton", background=[("disabled", "#5b4a33"), ("active", "#eeb872")])
        s.configure("Carte.TFrame", background=CARTE)
        s.configure("Carte.TLabel", background=CARTE)
        s.configure("Doux.TLabel", background=CARTE, foreground=DOUX)
        s.configure("Titre.TLabel", background=CARTE, font=("Segoe UI Semibold", 12))
        s.configure("Grand.TLabel", font=("Segoe UI Semibold", 16))
        s.configure("TNotebook", background=FOND, borderwidth=0)
        s.configure("TNotebook.Tab", background="#2a2522", foreground=DOUX, padding=(16, 7))
        s.map("TNotebook.Tab", background=[("selected", CARTE)], foreground=[("selected", TEXTE)],
              padding=[("selected", (16, 7))], expand=[("selected", (0, 0, 0, 0))])
        s.map("TCombobox", fieldbackground=[("readonly", CHAMP)], foreground=[("readonly", TEXTE)])
        s.configure("Vertical.TScrollbar", background="#3b332d", arrowcolor=DOUX)

    def carte(self, parent, titre, aide=""):
        c = ttk.Frame(parent, style="Carte.TFrame", padding=(16, 10))
        c.pack(fill="x")
        ttk.Label(c, text=titre, style="Titre.TLabel").pack(anchor="w")
        if aide:
            ttk.Label(c, text=aide, style="Doux.TLabel", wraplength=900, justify="left").pack(anchor="w", pady=(2, 0))
        ligne = ttk.Frame(c, style="Carte.TFrame")
        ligne.pack(fill="x", pady=(8, 0))
        return ligne

    def bouton(self, parent, texte, action, fort=False, libre=False):
        b = ttk.Button(parent, text=texte, command=action, style="Fort.TButton" if fort else "TButton")
        b.pack(side="left", padx=(0, 8), pady=2)
        if not libre:
            self.boutons.append(b)
        return b

    def zone_texte(self, parent):
        cadre = ttk.Frame(parent)
        t = tk.Text(cadre, bg=CHAMP, fg=TEXTE, font=("Consolas", 9), relief="flat", wrap="word", state="disabled",
                    padx=10, pady=8, height=8, selectbackground="#5b4a33")
        barre = ttk.Scrollbar(cadre, command=t.yview)
        t.configure(yscrollcommand=barre.set)
        barre.pack(side="right", fill="y")
        t.pack(side="left", fill="both", expand=True)
        return cadre, t

    @staticmethod
    def ecrire(zone, texte, remplacer=False):
        en_bas = zone.yview()[1] > 0.99
        zone.configure(state="normal")
        if remplacer:
            zone.delete("1.0", "end")
        zone.insert("end", texte)
        zone.configure(state="disabled")
        if en_bas or remplacer:
            zone.see("end")

    # --- lien entre les operations et la fenetre --------------------------
    def brancher(self):
        """Les scripts affichent dans le journal et posent leurs questions dans des fenetres."""
        app = self

        class Journal:
            encoding = "utf-8"

            def write(self, texte):
                app.verifier_annulation()
                app.file.put(("journal", texte))
                return len(texte)

            def flush(self):
                pass

        sys.stdout = Journal()
        srv.oui = lambda q: self.interroger(lambda: messagebox.askyesno("Confirmer", q, parent=self))
        srv.demander = lambda q: (self.interroger(lambda: simpledialog.askstring("MugSMP", q, parent=self)) or "").strip()

        def pause(secondes):
            fin = time.monotonic() + secondes
            while (reste := fin - time.monotonic()) > 0:
                self.verifier_annulation()
                time.sleep(min(reste, 0.2))
        srv.pause = pause
        pub.SANS_FENETRE = getattr(pub.subprocess, "CREATE_NO_WINDOW", 0)

    def verifier_annulation(self):
        if self.annule.is_set() and threading.current_thread() is self.travail:
            self.annule.clear()
            raise KeyboardInterrupt

    def interroger(self, question):
        """Pose une question depuis un autre fil et attend la reponse."""
        reponse, pret = [], threading.Event()
        self.file.put(("question", question, reponse, pret))
        pret.wait()
        return reponse[0]

    def vider(self):
        journal = []
        try:
            while True:
                genre, *reste = self.file.get_nowait()
                if genre == "journal":
                    journal.append(reste[0])
                elif genre == "faire":
                    reste[0]()
                else:
                    question, reponse, pret = reste
                    if journal and hasattr(self, "journal"):
                        self.ecrire(self.journal, "".join(journal))
                        journal = []
                    try:
                        reponse.append(question())
                    except Exception:
                        reponse.append(None)
                    pret.set()
        except queue.Empty:
            pass
        if journal and hasattr(self, "journal"):
            self.ecrire(self.journal, "".join(journal))
        self.after(80, self.vider)

    def lancer(self, nom, action, ensuite=None):
        """Execute une operation sans bloquer la fenetre. Une seule a la fois."""
        if self.travail:
            messagebox.showinfo("Patiente", "Une opération est déjà en cours.", parent=self)
            return
        self.annule.clear()

        def fil():
            resultat, erreur = None, None
            try:
                resultat = action()
            except SystemExit as e:
                erreur = str(e) if e.code else None
            except KeyboardInterrupt:
                erreur = "Opération arrêtée. Vérifie si le serveur est allumé."
            except srv.Refus as e:
                erreur = f"DatHost a refusé : {e}"
            except Exception as e:
                erreur = f"Erreur inattendue ({type(e).__name__}) : {e}"
            self.file.put(("faire", lambda: self.fini(nom, resultat, erreur, ensuite)))

        self.travail = threading.Thread(target=fil, daemon=True)
        if self.h and hasattr(self, "journal"):
            self.ecrire(self.journal, f"\n=== {time.strftime('%H:%M')}  {nom}\n")
            self.bas.select(1)
            self.activer()
        self.travail.start()

    def fini(self, nom, resultat, erreur, ensuite):
        self.travail = None
        if hasattr(self, "journal"):
            self.ecrire(self.journal, f"{erreur}\n" if erreur else "Terminé.\n")
            self.activer()
        self.reveil.set()
        if erreur:
            messagebox.showwarning(nom, erreur, parent=self)
        elif ensuite:
            ensuite(resultat)

    def report_callback_exception(self, genre, erreur, trace):
        messagebox.showerror("Erreur inattendue", f"{genre.__name__} : {erreur}", parent=self)

    def activer(self):
        for b in self.boutons:
            b.state(["disabled" if self.travail else "!disabled"])
        self.stop.state(["!disabled" if self.travail else "disabled"])

    def fermer(self):
        if self.travail and hasattr(self, "journal") and not messagebox.askyesno(
                "Fermer ?", "Une opération est en cours. Si tu fermes, elle s'arrête au milieu et le serveur peut rester éteint.\n\nFermer quand même ?",
                parent=self):
            return
        self.destroy()

    # --- connexion ---------------------------------------------------------
    def ecran_connexion(self):
        try:
            memoire = json.loads(MEMOIRE.read_text(encoding="utf-8"))
        except (OSError, ValueError):
            memoire = {}
        self.cadre = ttk.Frame(self, style="Carte.TFrame", padding=30)
        self.cadre.place(relx=.5, rely=.45, anchor="center")
        ttk.Label(self.cadre, text="Connexion à DatHost", style="Titre.TLabel", font=("Segoe UI Semibold", 16)).pack(anchor="w")
        champs = {}
        for cle, nom in (("email", "E-mail du compte"), ("mot", "Mot de passe DatHost"),
                         ("proprio", "E-mail du propriétaire (vide si le serveur est sur ce compte)")):
            ttk.Label(self.cadre, text=nom, style="Doux.TLabel").pack(anchor="w", pady=(12, 2))
            champs[cle] = ttk.Entry(self.cadre, width=52, show="•" if cle == "mot" else "")
            champs[cle].insert(0, memoire.get(cle, "") if cle != "mot" else "")
            champs[cle].pack(fill="x", ipady=4)
        ttk.Label(self.cadre, style="Doux.TLabel", wraplength=430, justify="left", text=(
            "Compte Google ? Il faut un mot de passe DatHost, pas celui de Google : clique sur « Créer un mot de passe » "
            "et mets ton adresse Google. Rien n'est enregistré à part les e-mails.")).pack(anchor="w", pady=14)
        ligne = ttk.Frame(self.cadre, style="Carte.TFrame")
        ligne.pack(fill="x")
        self.boutons = []

        def connecter(_=None):
            email, mot, proprio = (champs[c].get() for c in ("email", "mot", "proprio"))
            if not email.strip() or not mot:
                messagebox.showinfo("Connexion", "Remplis l'e-mail et le mot de passe.", parent=self)
                return

            def action():
                h = srv.DatHost()
                h.connecter(email.strip(), mot, proprio.strip())
                return h, h.serveurs()
            self.lancer("Connexion", action, lambda r: self.choisir(*r, email.strip(), proprio.strip(), memoire.get("id")))
        self.bouton(ligne, "Se connecter", connecter, fort=True)
        self.bouton(ligne, "Créer un mot de passe", lambda: webbrowser.open(OUBLI))
        champs["mot"].bind("<Return>", connecter)
        champs["mot" if memoire.get("email") else "email"].focus()

    def choisir(self, h, serveurs, email, proprio, dernier):
        if not serveurs:
            messagebox.showwarning("Connexion", "Aucun serveur Minecraft sur ce compte.\n\nS'il est sur un autre compte, "
                                   "remplis l'e-mail du propriétaire.", parent=self)
            return
        if len(serveurs) == 1:
            return self.ouvrir(h, serveurs[0], email, proprio)
        for w in self.cadre.winfo_children():
            w.destroy()
        ttk.Label(self.cadre, text="Quel serveur ?", style="Titre.TLabel").pack(anchor="w", pady=(0, 10))
        for s in serveurs:
            ttk.Button(self.cadre, text=s["name"] + ("  (dernier utilisé)" if s["id"] == dernier else ""), width=44,
                       command=lambda s=s: self.ouvrir(h, s, email, proprio)).pack(pady=4)

    def ouvrir(self, h, serveur, email, proprio):
        h.cible = serveur
        try:
            DIST.mkdir(exist_ok=True)
            MEMOIRE.write_text(json.dumps({"email": email, "proprio": proprio, "id": serveur["id"]}), encoding="utf-8")
        except OSError:
            pass
        self.cadre.destroy()
        self.ecran_principal(serveur)
        self.h = h
        threading.Thread(target=self.surveiller, args=(h,), daemon=True).start()

    # --- ecran principal ----------------------------------------------------
    def ecran_principal(self, serveur):
        self.boutons = []
        haut = ttk.Frame(self, padding=(18, 12, 18, 4))
        haut.pack(fill="x")
        gauche = ttk.Frame(haut)
        gauche.pack(side="left")
        ttk.Label(gauche, text=serveur["name"], style="Grand.TLabel").pack(anchor="w")
        droite = ttk.Frame(haut)
        droite.pack(side="right")
        self.bouton(droite, "Allumer", self.allumer, fort=True)
        self.bouton(droite, "Redémarrer", self.redemarrer)
        self.bouton(droite, "Éteindre", self.eteindre)
        ttk.Label(droite, text="Prévenir").pack(side="left", padx=(10, 4))
        self.delai = ttk.Spinbox(droite, from_=0, to=60, width=4)
        self.delai.set(5)
        self.delai.pack(side="left")
        ttk.Label(droite, text="min avant").pack(side="left", padx=4)

        self.voyant = ttk.Label(self, text="Lecture de l'état...", foreground=DOUX)
        self.voyant.pack(anchor="w", padx=18, pady=(0, 10))

        # Le bas d'abord : les onglets prennent leur taille, le reste va a la console.
        self.onglets = ttk.Notebook(self)
        self.onglets.pack(fill="x", padx=18)
        self.bas = ttk.Notebook(self)
        self.bas.pack(fill="both", expand=True, padx=18, pady=(10, 14))
        for nom, remplir in (("Pack", self.page_pack), ("Joueurs", self.page_joueurs), ("Monde et paliers", self.page_monde),
                             ("Réglages", self.page_reglages), ("Fichiers", self.page_fichiers)):
            page = ttk.Frame(self.onglets, style="Carte.TFrame", padding=(0, 6))
            self.onglets.add(page, text=nom)
            remplir(page)

        page = ttk.Frame(self.bas)
        self.bas.add(page, text="Console du serveur")
        saisie = ttk.Frame(page)
        saisie.pack(side="bottom", fill="x", pady=(6, 0))
        self.commande = ttk.Entry(saisie)
        self.commande.pack(side="left", fill="x", expand=True, ipady=4)
        self.commande.bind("<Return>", lambda _: self.saisir())
        ttk.Button(saisie, text="Envoyer", command=self.saisir).pack(side="left", padx=(8, 0))
        cadre, self.console = self.zone_texte(page)
        cadre.pack(fill="both", expand=True)

        page = ttk.Frame(self.bas)
        self.bas.add(page, text="Journal de l'app")
        ligne = ttk.Frame(page)
        ligne.pack(side="bottom", fill="x", pady=(6, 0))
        self.stop = ttk.Button(ligne, text="Arrêter l'opération", command=self.annuler)
        self.stop.pack(side="right")
        cadre, self.journal = self.zone_texte(page)
        cadre.pack(fill="both", expand=True)
        self.activer()

    def page_pack(self, p):
        if not PROJET:
            self.carte(p, "Mettre à jour le pack", "Cette copie de l'app gère le serveur, mais ne contient pas le modpack. Pour publier une mise à jour, "
                       "récupère le projet sur GitHub et ouvre « Gestion du serveur.bat » dans son dossier tools.")
            return
        l = self.carte(p, "Mise à jour complète",
                       "Tests, archives, annonce aux joueurs, envoi au serveur, puis GitHub. GitHub ne change que si l'envoi a réussi.")
        self.bouton(l, "Publier la mise à jour", self.publier, fort=True)
        self.bouton(l, "Vérifier sans rien envoyer", self.verifier)
        self.bouton(l, "Récupérer le travail de l'autre (GitHub)", lambda: self.lancer("Récupération depuis GitHub", pub.recuperer))
        l = self.carte(p, "Serveur seulement", "Pour la première installation ou pour réparer. Les joueurs, eux, ne reçoivent rien.")
        self.bouton(l, "Comparer avec le serveur", lambda: self.lancer("Comparaison", lambda: self.h.envoyer(comparer=True)))
        self.bouton(l, "Envoyer le pack", lambda: self.envoyer(False))
        self.bouton(l, "Tout renvoyer", lambda: self.envoyer(True))

    def page_joueurs(self, p):
        l = self.carte(p, "Un joueur", "Le serveur doit être allumé.")
        ttk.Label(l, text="Pseudo", style="Carte.TLabel").pack(side="left", padx=(0, 6))
        self.pseudo = ttk.Entry(l, width=22)
        self.pseudo.pack(side="left", ipady=3, padx=(0, 14))
        self.bouton(l, "Qui est connecté ?", lambda: self.ordre("list"))
        for groupe in ((("Ajouter à la liste blanche", "whitelist add {}", ""), ("Retirer de la liste blanche", "whitelist remove {}", ""),
                        ("Donner les droits d'admin", "op {}", "Donner tous les droits d'admin à {} ?"), ("Retirer les droits", "deop {}", "")),
                       (("Expulser", "kick {}", "Expulser {} ?"), ("Bannir", "ban {}", "Bannir {} ?"), ("Débannir", "pardon {}", ""),
                        ("Réinitialiser son mot de passe", "authmug reset {}", "Effacer le mot de passe de {} ? Il devra en créer un nouveau."))):
            l = ttk.Frame(p, style="Carte.TFrame", padding=(16, 2))
            l.pack(fill="x")
            for nom, commande, question in groupe:
                self.bouton(l, nom, lambda c=commande, q=question: self.ordre_joueur(c, q))
        l = self.carte(p, "Avant l'ouverture", "Tous les joueurs repartent comme à leur première connexion. La carte, les droits d'admin et les mots de passe restent. "
                       "Une copie est gardée sur ce PC.")
        self.bouton(l, "Remettre tous les joueurs à zéro", self.remise_a_zero)
        l = self.carte(p, "Message à tout le monde")
        annonce = ttk.Entry(l, width=70)
        annonce.pack(side="left", ipady=3, padx=(0, 8))

        def dire(_=None):
            if texte := " ".join(annonce.get().split()):
                self.ordre("say " + texte)
                annonce.delete(0, "end")
        annonce.bind("<Return>", dire)
        self.bouton(l, "Envoyer", dire)

    def page_monde(self, p):
        l = self.carte(p, "Générer la carte à l'avance", "Plusieurs heures, sans joueurs. Si la mémoire se remplit : pause, redémarrer, reprendre.")
        ttk.Label(l, text="Rayon", style="Carte.TLabel").pack(side="left", padx=(0, 6))
        rayon = ttk.Entry(l, width=8)
        rayon.insert(0, "5200")
        rayon.pack(side="left", ipady=3, padx=(0, 8))

        def generer():
            r = rayon.get().strip()
            if not r.isdigit() or not 100 <= int(r) <= 20000:
                messagebox.showinfo("Rayon", "Mets un rayon entre 100 et 20000 blocs.", parent=self)
            else:
                self.ordre(f"chunky start minecraft:overworld circle 0 0 {int(r)}", f"Générer la carte sur {r} blocs autour du centre ?")
        self.bouton(l, "Commencer", generer, fort=True)
        for nom, c in (("Pause", "chunky pause"), ("Reprendre", "chunky continue"), ("Avancement", "chunky progress")):
            self.bouton(l, nom, lambda c=c: self.ordre(c))
        l = self.carte(p, "Paliers", "« Régler » change le palier de tout le serveur.")
        self.bouton(l, "Voir le palier", lambda: self.ordre("palier"))
        for n in range(1, 5):
            self.bouton(l, f"Régler au palier {n}", lambda n=n: self.ordre(f"palier set {n}", f"Mettre tout le serveur au palier {n} ?"))
        l = self.carte(p, "Événements")
        self.bouton(l, "Changer le contrat", lambda: self.ordre("contrat suivant", "Remplacer le contrat de la semaine ?"))
        self.bouton(l, "Lancer le boss du samedi", lambda: self.ordre("samedi lancer", "Lancer le boss du samedi maintenant ?"))
        self.bouton(l, "Lancer l'ouverture", lambda: self.ordre("ouverture", "Lancer la cérémonie d'ouverture pour tout le monde ?"))
        self.bouton(l, "Sauvegarder le monde maintenant", lambda: self.ordre("save-all"))

    def page_reglages(self, p):
        l = self.carte(p, "server.properties", "Les changements comptent au prochain démarrage. Seules ces lignes sont modifiées.")
        self.bouton(l, "Lire les réglages du serveur", self.lire_props)
        self.bouton(l, "Mettre les valeurs conseillées", self.conseiller)
        self.bouton(l, "Enregistrer", self.garder_props, fort=True)
        grille = ttk.Frame(p, style="Carte.TFrame", padding=(16, 2))
        grille.pack(fill="x")
        self.champs = {}
        for n, (cle, nom, conseil, choix) in enumerate(REGLAGES):
            col = n % 2 * 2
            ttk.Label(grille, text=nom + (f"  (conseillé : {conseil})" if conseil else ""), style="Carte.TLabel").grid(
                row=n // 2, column=col, sticky="w", pady=3, padx=(0 if not col else 24, 8))
            w = ttk.Combobox(grille, values=choix, state="readonly", width=14) if choix else ttk.Entry(grille, width=17)
            w.grid(row=n // 2, column=col + 1, sticky="w")
            self.champs[cle] = w

    def page_fichiers(self, p):
        l = self.carte(p, "En cas de plantage", "Télécharge le dernier journal du serveur et le dernier rapport de plantage, puis ouvre le dossier.")
        self.bouton(l, "Récupérer les journaux", lambda: self.lancer("Journaux", self.journaux, os.startfile))
        l = self.carte(p, "Copie du monde sur ce PC", "Le serveur doit être éteint. Peut prendre longtemps. Chaque copie est gardée à part.")
        self.bouton(l, "Copier le monde", lambda: self.lancer("Copie du monde", self.copier_monde, os.startfile))
        l = self.carte(p, "Autres")
        if PROJET:
            self.bouton(l, "Mettre à jour mon jeu (Prism fermé)", lambda: self.lancer("Mise à jour de mon jeu", lambda: pub.lancer(
                [("mon instance Prism", [sys.executable, "tools/sync_test_instance.py"])])))
        self.bouton(l, "Ouvrir le site DatHost", lambda: webbrowser.open(PANNEAU), libre=True)

    # --- etat et console -----------------------------------------------------
    def surveiller(self, h):
        while True:
            try:
                s = json.loads(h.appel("GET", h.chemin(), essais=1) or b"{}")
                lignes = h.console()
                self.file.put(("faire", lambda s=s, x=lignes: self.montrer(s, x)))
            except (SystemExit, Exception):
                self.file.put(("faire", lambda: self.voyant.configure(text="DatHost ne répond pas, nouvel essai...", foreground=ORANGE)))
            self.reveil.wait(5)
            self.reveil.clear()

    def montrer(self, s, lignes):
        self.etat = "autre" if not s or s.get("booting") else "allume" if s.get("on") else "eteint"
        self.joueurs = s.get("players_online") or 0
        texte, couleur = {"allume": (f"Allumé, {self.joueurs} joueur(s)", VERT), "eteint": ("Éteint", ROUGE)}.get(self.etat, ("Démarrage...", ORANGE))
        disque, maxi = s.get("disk_usage_bytes"), s.get("max_disk_usage_gb")
        if disque:
            texte += f"   |   disque : {disque / 1e9:.1f} Go" + (f" sur {maxi}" if maxi else "")
        adresse, port = s.get("custom_domain") or s.get("ip"), (s.get("ports") or {}).get("game")
        if adresse:
            texte += f"   |   {adresse}" + (f":{port}" if port else "")
        if s.get("server_error"):
            texte += f"   |   {s['server_error']}"
            couleur = ROUGE
        self.voyant.configure(text=texte, foreground=couleur)
        propre = re.sub(r"\x1b\[[0-9;]*[A-Za-z]|§.", "", "\n".join(str(x).rstrip("\r\n") for x in lignes)) + "\n"
        if propre != self.console_vue:
            self.console_vue = propre
            self.ecrire_console(propre)

    def ecrire_console(self, texte):
        position, en_bas = self.console.yview()[0], self.console.yview()[1] > 0.99
        self.ecrire(self.console, texte, remplacer=True)
        if not en_bas:
            self.console.yview_moveto(position)

    def ordre(self, commande, question=""):
        """Envoie une commande au serveur et montre la console."""
        if self.etat != "allume":
            messagebox.showinfo("Serveur", "Le serveur doit être allumé.", parent=self)
            return
        if question and not messagebox.askyesno("Confirmer", question, parent=self):
            return
        h = self.h
        self.bas.select(0)

        def fil():
            try:
                h.commande(commande)
                time.sleep(1)
                self.reveil.set()
            except (SystemExit, srv.Refus) as e:
                self.file.put(("faire", lambda m=str(e): messagebox.showwarning("Console", m, parent=self)))
        threading.Thread(target=fil, daemon=True).start()

    def saisir(self):
        if texte := " ".join(self.commande.get().split()).lstrip("/"):
            if self.etat == "allume":
                self.commande.delete(0, "end")
            self.ordre(texte)

    def ordre_joueur(self, commande, question):
        pseudo = self.pseudo.get().strip()
        if not re.fullmatch(r"[A-Za-z0-9_]{2,16}", pseudo):
            messagebox.showinfo("Pseudo", "Écris un pseudo valide.", parent=self)
            return
        self.ordre(commande.format(pseudo), question.format(pseudo))

    def annuler(self):
        if self.travail and messagebox.askyesno("Arrêter ?", "Arrêter l'opération dès que possible ?\n\nLe serveur peut rester éteint.", parent=self):
            self.annule.set()

    # --- operations ----------------------------------------------------------
    def minutes(self):
        v = self.delai.get().strip()
        return min(int(v), 60) if v.isdigit() else 5

    def etat_sur(self):
        """Etat relu a l'instant : celui affiche peut avoir quelques secondes."""
        etat, joueurs = self.h.etat()
        if etat == "autre":
            sys.exit("Le serveur est en train de démarrer. Attends un peu, puis recommence.")
        return etat, joueurs

    def allumer(self):
        def action():
            if self.etat_sur()[0] == "allume":
                return print("Il est déjà allumé.")
            self.h.allumer()
            pub.attendre(self.h, "allume", 15)
        self.lancer("Démarrage", action)

    def couper(self, minutes, question, *annonce):
        """Eteint apres accord. Rend vrai si le serveur etait allume."""
        etat, joueurs = self.etat_sur()
        delai = minutes if joueurs else 0
        quand = f"dans {delai} min" if delai else "tout de suite"
        if not srv.oui(f"{joueurs} joueur(s) connecté(s).\n\n{question.format(quand)}" if etat == "allume" else question.format("maintenant")):
            sys.exit("Annulé, rien n'a changé.")
        if etat == "allume":
            pub.eteindre(self.h, delai, *annonce)
        return etat == "allume"

    def eteindre(self):
        m = self.minutes()

        def action():
            if self.etat_sur()[0] == "eteint":
                return print("Il est déjà éteint.")
            self.couper(m, "Éteindre le serveur {} ?", "Arrêt du serveur", "à plus tard")
        self.lancer("Arrêt", action)

    def redemarrer(self):
        m = self.minutes()

        def action():
            self.couper(m, "Redémarrer le serveur {} ?", "Redémarrage", "retour dans quelques minutes")
            self.h.allumer()
            pub.attendre(self.h, "allume", 15)
        self.lancer("Redémarrage", action)

    def envoyer(self, tout):
        m = self.minutes()

        def action():
            if not os.path.isfile(srv.PACK):
                sys.exit("Fais d'abord « Vérifier sans rien envoyer » : ça construit l'archive du serveur.")
            date = time.strftime("%d/%m à %H:%M", time.localtime(os.path.getmtime(srv.PACK)))
            allume = self.couper(m, f"Envoyer au serveur {{}} l'archive construite le {date} ?"
                                 + ("\n\nTous les fichiers seront renvoyés : les configs changées sur le serveur reviennent à celles du pack." if tout else ""))
            refuses = self.h.envoyer(tout, confirmer=False)
            if refuses:
                sys.exit(f"{len(refuses)} fichier(s) refusé(s), voir le journal. Le serveur est resté éteint.")
            if allume:
                self.h.allumer()
                pub.attendre(self.h, "allume", 15)
        self.lancer("Envoi du pack", action)

    def options(self, verifier):
        return argparse.Namespace(verifier=verifier, delai=self.minutes(), instance="MugSMP-S3-test", exaroton=False)

    def verifier(self):
        o = self.options(True)
        self.lancer("Vérification", lambda: pub.publier(o, self.h))

    def publier(self):
        o = self.options(False)
        self.lancer("Publication", lambda: pub.publier(o, self.h))

    def lire_props(self):
        def action():
            contenu = self.h.lire("server.properties")
            if contenu is None:
                sys.exit("Pas encore de server.properties : démarre le serveur une première fois.")
            return contenu.decode("utf-8", "surrogateescape")

        def montrer(texte):
            self.props = texte
            actuels = lire_reglages(texte)
            for cle, w in self.champs.items():
                self.remplir(w, actuels.get(cle, ""))
        self.lancer("Lecture des réglages", action, montrer)

    @staticmethod
    def remplir(w, valeur):
        if isinstance(w, ttk.Combobox):
            w.set(valeur)
        else:
            w.delete(0, "end")
            w.insert(0, valeur)

    def conseiller(self):
        for cle, _, conseil, _ in REGLAGES:
            if conseil:
                self.remplir(self.champs[cle], conseil)

    def garder_props(self):
        if self.props is None:
            messagebox.showinfo("Réglages", "Lis d'abord les réglages du serveur.", parent=self)
            return
        avant = lire_reglages(self.props)
        neufs = {c: w.get().strip() for c, w in self.champs.items() if w.get().strip() != avant.get(c, "")}
        for cle in ("max-players", "view-distance", "simulation-distance", "spawn-protection"):
            if cle in neufs and not neufs[cle].isdigit():
                messagebox.showinfo("Réglages", f"{cle} doit être un nombre.", parent=self)
                return
        if not neufs:
            messagebox.showinfo("Réglages", "Rien n'a changé.", parent=self)
            return
        if not messagebox.askyesno("Confirmer", "Enregistrer sur le serveur ?\n\n" + "\n".join(
                f"{c} : {avant.get(c, '(absent)')} → {v}" for c, v in neufs.items()), parent=self):
            return

        def action():
            # Relu juste avant : le serveur a pu y toucher depuis.
            texte = changer_reglages((self.h.lire("server.properties") or b"").decode("utf-8", "surrogateescape"), neufs)
            self.h.ecrire("server.properties", texte.encode("utf-8", "surrogateescape"))
            relu = lire_reglages((self.h.lire("server.properties") or b"").decode("utf-8", "surrogateescape"))
            if any(relu.get(c) != v for c, v in neufs.items()):
                sys.exit("DatHost n'a pas gardé tous les changements. Règle-les plutôt sur leur site.")
            print("Enregistré. Ça comptera au prochain démarrage.")
            return texte
        self.lancer("Réglages", action, lambda t: setattr(self, "props", t))

    def journaux(self):
        dossier = DIST / "journaux-serveur"
        dossier.mkdir(parents=True, exist_ok=True)
        voulus = ["logs/latest.log"]
        rapports = sorted(n for n in self.h.lister("crash-reports") if n.endswith(".txt") and Path(n).name == n)
        voulus += ["crash-reports/" + n for n in rapports[-1:]]
        for chemin in voulus:
            contenu = self.h.lire(chemin)
            if contenu is None:
                print("absent :", chemin)
                continue
            (dossier / chemin.rpartition("/")[2]).write_bytes(contenu)
            print("reçu :", chemin)
        return str(dossier)

    def monde(self):
        props = lire_reglages((self.h.lire("server.properties") or b"").decode("utf-8", "replace"))
        return props.get("level-name", "").strip() or "world"

    def remise_a_zero(self):
        m = self.minutes()

        def action():
            allume = self.couper(m, "Éteindre le serveur {} pour remettre les joueurs à zéro ?\n\nRien n'est effacé avant ta dernière confirmation.",
                                 "Remise à zéro avant l'ouverture", "à tout de suite")
            remise_a_zero.remettre(self.h, self.monde(), DIST / "sauvegardes" / f"joueurs-{time.strftime('%Y-%m-%d-%Hh%M%S')}")
            if allume:
                self.h.allumer()
                pub.attendre(self.h, "allume", 15)
        self.lancer("Remise à zéro des joueurs", action)

    def copier_monde(self):
        if self.h.etat()[0] != "eteint":
            sys.exit("Éteins d'abord le serveur, sinon la copie peut être abîmée.")
        monde = self.monde()
        dossier = DIST / "sauvegardes"
        dossier.mkdir(parents=True, exist_ok=True)
        sortie = dossier / f"monde-{time.strftime('%Y-%m-%d-%Hh%M')}.zip"
        self.h.telecharger(monde, str(sortie))
        try:
            with zipfile.ZipFile(sortie) as z:
                complet = any(n.rpartition("/")[2] == "level.dat" for n in z.namelist())
        except zipfile.BadZipFile:
            complet = False
        if not complet:
            sys.exit(f"Attention : la copie ne contient pas de monde valide ({sortie.name}). Ne compte pas dessus.")
        print(f"{sortie.name} : {sortie.stat().st_size / 1e6:.0f} Mo")
        return str(dossier)


if __name__ == "__main__":
    try:
        ctypes.windll.shcore.SetProcessDpiAwareness(1)
    except (AttributeError, OSError):
        pass
    App().mainloop()
