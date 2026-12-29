# Structure du livre de quêtes

Un fichier JSON par chapitre dans `quetes/structure/`. Le générateur (`python tools/build_quests.py`) en fait le livre FTB Quests et crée `quetes/textes/<chapitre>.txt`, où les titres, sous-titres et descriptions sont écrits **à la main par les deux responsables du serveur**. La structure ne contient donc aucun texte destiné aux joueurs, seulement des repères.

## À qui s'adresse le livre

Dix à douze joueurs, dont la majorité n'a **jamais joué à Minecraft moddé**. Le livre doit leur apprendre chaque mod pas à pas : une quête par étape réelle (une ressource à trouver, une machine à fabriquer, un outil à obtenir), dans l'ordre où on les rencontre, sans sauter d'étape intermédiaire. Mieux vaut trois petites quêtes qu'une grosse. Un chapitre couvre tout ce qu'un joueur peut faire d'utile avec le mod, pas seulement le début.

## Format d'un chapitre

```json
{
 "nom": "create_bases",
 "repere": "Create : les bases",
 "icone": "create:cogwheel",
 "groupe": "tech",
 "ordre": 10,
 "quetes": [
  {"cle": "cb_alliage", "repere": "L'alliage d'andésite", "icone": "create:andesite_alloy",
   "x": 2, "y": 0, "apres": ["cb_andesite"],
   "taches": [["item", "create:andesite_alloy", 16]], "xp": 20,
   "note": "andésite + pépites de fer, en fabrication ou au mélangeur"}
 ],
 "rappels": [{"quete": "p_palier2", "x": 15, "y": 0}]
}
```

- `nom` : nom du fichier sans `.json`, en minuscules sans accent.
- `repere` : titre provisoire, court, en français. Ce n'est pas de la rédaction : un nom d'étape, pas une phrase.
- `groupe` : `demarrer`, `serveur`, `tech`, `magie`, `aventure` ou `artisan`. `ordre` : rang dans le groupe.
- `cle` : unique dans **tout** le livre. Préfixe de deux à quatre lettres propre au chapitre, puis `_`, puis un mot. Ne jamais renommer une clé existante.
- `icone` : **obligatoire sur chaque quête**, un identifiant d'objet du pack qui représente l'étape (l'objet demandé, la machine, l'œuf d'apparition d'un boss, un bloc typique d'une dimension).
- `x`, `y` : position en cases. `apres` : clés des quêtes à finir avant (peut être dans un autre chapitre).
- `taches`, une ou plusieurs :
  - `["item", "mod:objet", quantité]` : avoir l'objet en inventaire ;
  - `["choix", "mod:{bois}_chair", quantité, "Chaise (bois au choix)"]` : n'importe quelle variante ; `{bois}` ou `{couleur}` à la place du bois ou de la couleur, puis le libellé affiché ;
  - `["kill", "mod:créature", nombre]` : vaincre ;
  - `["dim", "mod:dimension"]` : entrer dans une dimension ;
  - `["succes", "mod:nom_du_succes", "Libellé affiché"]` : remplie toute seule quand le joueur obtient ce succès du mod (à préférer à la case à cocher) ; la liste est dans `quetes/outils/ids.json`, clé `succes` ;
  - `["item", "mod:objet", quantité, {"mod:composant": valeur}, "Libellé"]` : un objet précis, par exemple un modèle de données de zombie ;
  - `["parmi", ["mod:objet1", "mod:objet2"], quantité, "Libellé"]` : n'importe quel objet de la liste ;
  - `["structure", "mod:structure" ou "#liste", "Libellé"]` et `["biome", "mod:biome" ou "#liste", "Libellé"]` : entrer dans un lieu ; les listes sont dans `_lieux.json` ;
  - `["stat", "minecraft:aviate_one_cm", valeur, "Libellé"]` : une statistique du jeu atteint une valeur ;
  - `["don", "mod:objet", quantité, "Libellé"]` : les objets sont **pris** au joueur, en plusieurs fois et à plusieurs dans l'équipe ; une usine peut les livrer dans un écran de tâche de FTB Quests (`ftbquests:screen_1`) ;
  - `["script", "Libellé"]` : validée par un script KubeJS (voir `quetes_modeles.js`) ;
  - `["check"]` : case à cocher, pour ce qui ne se mesure pas (une explication, un geste) ;
  - `["palier"]` : réservé aux trois quêtes de palier.
- `xp` : récompense en points d'expérience (10 à 30 pour une petite étape, 50 à 150 pour une machine importante, 200 à 500 pour un boss ou une fin de chapitre). Les pièces sont ajoutées toutes seules, d'après `xp`.
- Récompense au choix : ajoutée toute seule à partir de 100 `xp`, ou pour un boss à partir de 150. Les objets proposés viennent de `_recompenses.json`, selon la voie du chapitre et le palier de la quête. `"recompense"` force le résultat : `"boss"`, `"grande"` ou `"aucune"`.
- `"cadeaux"` : objets donnés en plus, `[["mod:objet", nombre], …]`. `"minimum"` : nombre de quêtes de `apres` à finir pour ouvrir celle-ci (toutes par défaut).
- Facultatifs : `"facultative": true` (ne bloque rien, s'affiche en cœur), `"forme"` (`circle`, `square`, `rsquare`, `diamond`, `pentagon`, `hexagon`, `octagon`, `heart`, `gear`), `"taille"` (1 par défaut, 1,5 ou 2 pour une étape clé).
- `"composants"` : composants de l'icône, pour montrer un objet précis. `"lignes": false` cache les lignes de la quête ; elles réapparaissent au survol.
- `images` (sur le chapitre) : `[{"image": "mod:textures/….png", "x": 0, "y": -6, "h": 4}]`, `h` en cases. **Seulement des textures déjà présentes dans le jeu ou les mods, aucune image fabriquée.** Rien des mods secrets. La taille en pixels de chaque image est dans `quetes/outils/ids.json`, clé `images`. Une image ne doit toucher aucune quête.
- `note` : fait utile aux rédacteurs, **vérifié dans les fichiers du mod** (comment ça se fabrique, où ça se trouve). Affiché en commentaire dans le fichier de textes, jamais dans le livre. Ne rien écrire qu'on n'a pas vérifié.
- `rappels` : affiche dans ce chapitre une quête d'un autre chapitre (en général un palier), juste avant ce qu'elle débloque.

## Paliers

Le serveur avance par paliers communs. Clés des quêtes de palier : `p_palier2`, `p_palier3`, `p_palier4`. Toute quête qui demande quelque chose d'inaccessible avant un palier doit avoir ce palier dans `apres`, et le chapitre doit le montrer par un rappel.

- **Palier 1** (départ) : Overworld seulement.
- **Palier 2** : Nether, Twilight Forest, Bumblezone. Tout ce qui demande un blaze, de la netherrack, du quartz, du laiton de Create arrive ici.
- **Palier 3** : Undergarden, Otherside (Deeper and Darker), End.
- **Palier 4** : Aether, Eternal Starlight, vol (élytre, jetpacks, Aeronautics), Create Nuclear.

Les recettes verrouillées par palier sont listées dans `kubejs/server_scripts/mugsmp/paliers.js` (`MUGSMP_RECETTES`, `MUGSMP_DIMENSIONS`). Faits déjà vérifiés : le laiton demande un brûleur à blaze (palier 2) ; les rails, le déployeur, les fabricateurs mécaniques, les roues de broyage et le quartz par broyage demandent du laiton (palier 2) ; les waystones ne se fabriquent pas.

Mods secrets, **à ne jamais mentionner** : Mahou Tsukai, Dimensional Doors, Goety. Ars Nouveau n'est pas dans le pack.

## Disposition

- La première quête du chapitre est le point de départ, en gros (`"forme": "octagon", "taille": 2`), en (0, 0).
- Des branches courtes partent du départ ou d'une ligne principale, une par thème. Pas de longue ligne unique : au-delà de six ou sept quêtes alignées, on bifurque.
- Deux quêtes voisines sont à 2 cases l'une de l'autre (1,5 au minimum). Une grosse quête demande plus de place.
- Les étapes clés (machine centrale, matériau qui ouvre la suite) en `octagon` taille 1,5.
- Le rappel d'un palier se place juste avant la première quête qu'il débloque.

## Outils

```
python quetes/outils/objets.py "^create:.*press"      cherche des objets du pack (expression régulière)
python quetes/outils/recettes.py "^create:deployer$"  affiche les recettes qui produisent un objet
python tools/build_quests.py --verifier quetes/structure/<chapitre>.json
```

`quetes/outils/ids.json` contient tous les objets (`items`), créatures (`ents`) et succès (`succes`) du pack. Les fichiers des mods sont dans `%APPDATA%\PrismLauncher\instances\MugSMP-S3-test\minecraft\mods` (lecture seule) : on peut y lire recettes, tables de butin, avancements et livres de guide (Patchouli, Modonomicon) pour vérifier un ordre de progression.

Le vérificateur doit afficher `0 erreur(s)` : objets, créatures et icônes existants, dépendances connues, aucune quête trop proche d'une autre.
