# MugSMP Saison 3 — règles spéciales

Règles mises de côté pendant qu'on travaille sur le contenu du pack. Rien ici n'est encore appliqué dans les configs. Les points non validés sont marqués **(proposition)**.

## Freins au rush

- **End** : End Remastered, yeux répartis sur des structures et des boss différents. Objectif de serveur.
- **Villageois** : échanges rééquilibrés (datapack officiel « trade rebalance »), Mending rare.
- **Vol** (validé) : réservé aux derniers paliers. Create Jetpack et le jetpack de Stuff 'N Additions sont verrouillés au palier 4, comme l'élytre, les ailes d'Icarus et Aeronautics. Immersive Aircraft est retiré. Small Ships et les trains servent de transport avant ça.
- **Explorer's Compass** (validé) : débloqué par la progression (palier à fixer), et les structures secrètes et arènes de boss en sont exclues.
- **Minicarte** (validé) : le radar de Xaero ne montre pas les autres joueurs, sauf les alliés de la même équipe.
- **Créatures et boss** (validé) : vie et dégâts recalés par palier, pour que les boss des mods « vanilla » ne fondent pas face à l'équipement avancé. Appliqué aux 17 boss suivis, voir « Équilibrage des boss » plus bas. Les créatures ordinaires ne sont pas encore traitées.
- **Occultism** (validé) : les esprits mineurs (minerai infini) et le stockage sans fil sont verrouillés au palier 4. Le reste du mod est ouvert.
- **Événements de monde** (validé, écrit le 21 décembre 2026, pas encore testé en jeu) : les lunes spéciales d'Enhanced Celestials ne commencent qu'au palier 2. Le mod ne permet pas de savoir depuis un script quelle lune est en cours, donc le report touche toutes les lunes spéciales, pas seulement la lune de sang : tant que le palier 2 est fermé, le script des paliers remet une lune normale toutes les cinq secondes pendant la nuit, avec la commande du mod `/enhancedcelestials setLunarEvent`. À surveiller au premier test : un message de lune dans le chat malgré le report.
- **Chargement permanent de zones** (validé) : uniquement par FTB Chunks, avec une petite limite par équipe (nombre à fixer).
- **Carry On** (validé) : laissé tel quel, sans restriction.
- **Minage en veine** (validé) : FTB Ultimine limité à 16 blocs.
- **Générateurs de monstres** (proposition) : déplacement des générateurs d'Apotheosis restreint.
- **Waystones** (validé) : seulement les pierres trouvées dans le monde, pas de fabrication, coût en expérience selon la distance. Les trains, avions et bateaux gardent leur intérêt.
- **Téléporteurs de Silent's Gems** (validé) : gardés, mais verrouillés. Leurs recettes s'ouvrent au palier 4, en même temps que le vol.
- **Ressources infinies** : Create Ore Excavation et générateurs de pierre repoussés au palier 4.
- **Apotheosis** : butin puissant calé sur les paliers, pas disponible dès le début. Appliqué par le plafond des niveaux de monde, voir « Apotheosis et élytre » plus bas.
- **Bordure du monde (proposition)** : elle s'agrandit à chaque palier. Les joueurs restent proches au début, et chaque ouverture est un événement.

## Mods secrets (appliqué le 21 décembre 2026, pas encore vérifié en jeu)

Fichiers : `kubejs/server_scripts/mugsmp/secrets.js` et `kubejs/client_scripts/mugsmp/secrets.js`.

Leurs objets d'entrée ne se fabriquent plus et n'apparaissent pas dans JEI. On n'y accède qu'en trouvant un lot rare, dans un coffre précis ou sur une créature précise. Une fois le lot en main, le reste du mod se fabrique normalement. Avec Lootr, chaque joueur a son propre tirage.

| Mod | Ce qui est bloqué | Où se trouve le lot | Chance | Contenu du lot |
|---|---|---|---|---|
| Mahou Tsukai | Mortier, pilon, guide, harmoniseur, dague | Coffres de l'Ancient City | 2 % par coffre | Mortier, pilon, guide |
| Dimensional Doors | Signatures de faille | Coffres du manoir des bois | 5 % par coffre | Signature de faille, effaceur de faille, métier à tisser |
| Goety | L'infuseur maudit | Sur les sorciers du mod (warlocks) | 8 % par sorcier tué | L'infuseur maudit |

- **Goety** : ses créatures et ses structures restent visibles dans le monde, ce qui sert le mystère. Le mod garde aussi ses propres sources discrètes de matériaux (butin d'un de ses sorciers, fouilles archéologiques), mais sans infuseur elles ne mènent pas loin.
- Les lieux et les chances sont des propositions, réglables en tête du script.
- Aucune quête ne mentionne ces mods : le chapitre « Voie magie » dit seulement que d'autres savoirs existent. Les indices restent à écrire.

## Règles de serveur

- **Téléportation** (validé) : `/tpa` autorisé. `/home` autorisé avec un seul point par joueur et un temps de recharge. Les autres commandes de téléportation de FTB Essentials (`/back`, `/rtp`, `/spawn` à décider) sont désactivées.
- **Mort** (validé) : une tombe GraveStone garde l'inventaire.
- **Create Nuclear** (validé) : verrouillé au palier 4.
- **Armes légendaires (proposition)** : jamais fabricables, seulement sur des boss ou en donjon.
- À décider : PvP, taille des claims (FTB Chunks), durée du temps de recharge de `/home`.

## Mémoire

- PC le plus modeste du groupe : 8 Go. Cible : le pack doit tourner avec 5 Go alloués au jeu.
- Chargement à la demande de ModernFix activé dans `config/modernfix-mixins.properties`. À vérifier au premier lancement avec Connected Glass et Chipped.
- Mesures du 21 décembre 2026, 5 Go alloués, mémoire encore occupée après nettoyage :
  - en solo avant retraits : 4,5 Go, un gel d'une seconde toutes les 2 à 4 minutes ;
  - en solo après retrait des Diagonal et de Forgematica : 4,0 Go, un gel toutes les 5 minutes ;
  - client seul connecté au serveur dédié (28 minutes) : 3,6 Go, un seul gel d'une seconde.
  Conclusion : 5 Go suffisent en multijoueur ; le solo reste trop juste à 5 Go.
- Retirés pour la mémoire : Every Compat, Woodworks. Gardés malgré leur coût : tous les Macaw's, Chipped, Rechiseled. Diagonal Fences/Walls/Windows et Forgematica retirés le 21 décembre 2026 après mesure (voir AJOUTS.md).
- Premier test à 5 Go (20 décembre 2026) : le jeu atteint le menu, mais la création d'un monde sature la mémoire. WorldEdit retiré pour cette raison. Si ça ne suffit pas, le suivant sur la liste est Diagonal Walls : il crée une copie à 1024 états de chaque mur de chaque mod.

## Appliqué dans les configs (21 décembre 2026, pas encore vérifié en jeu)

- **Téléportation** (`defaultconfigs/ftbessentials-server.snbt`) : `/home` limité à un point, recharge de 30 minutes, 5 secondes d'attente ; `/tpa` avec 60 secondes de recharge ; `/spawn` gardé avec 10 minutes de recharge ; `/back`, `/rtp` et `/playerspawn` désactivés. Les commandes d'établi, d'enclume, de coffre de l'Ender, de forge et de tailleur de pierre à distance sont désactivées aussi.
- **Waystones** (`kubejs/server_scripts/mugsmp/waystones.js`) : toutes les recettes du mod sont retirées. Le coût en expérience selon la distance est le réglage par défaut du mod (1 niveau par 100 blocs, 27 au plus).
- **Dimensional Doors** (`config/dimdoors-config.json5`) : failles et portails naturels interdits dans les neuf dimensions du pack. L'accès caché reste à faire.
- **Minicarte** (`config/xaero/minimap/default_radar_categories_server.json`) : les joueurs des autres équipes ne s'affichent plus sur le radar. À vérifier en multijoueur, y compris que les alliés FTB Teams restent visibles.
- **FTB Ultimine** (`config/ftbultimine-server.snbt`) : 16 blocs au plus par action, au lieu de 64.
- **Matériaux unifiés** (`config/almostunified/`) : un seul objet par matériau en double, choisi dans cet ordre : vanilla, Create, Crafts & Additions, The Factory Must Grow, Silent's Gems, Silent Gear, Occultism, puis les autres. Concernés : acier, fonte, plomb, bronze, argent, rubis, salpêtre, plaques de zinc et d'alliage, fils de cuivre, tiges de fer, pépites de cuivre, poudres d'obsidienne et de perle de l'Ender, graines de lin, pâte à pain. Les minerais en double ne sont générés qu'une fois, et les minerais lâchent l'objet unifié. Laissés à part exprès : les minerais propres à chaque dimension, les bâtons des autres bois, et les quartz de Malum et d'Eternal Starlight.
- **Maïs** (validé) : Corn Delight et Cultural Delights restent tous les deux, avec chacun son plant de maïs. Pas de fusion.
- **Palier 4 par les matériaux de l'End** (`kubejs/server_scripts/mugsmp/palier4.js`) : ces recettes exigent désormais une carapace de shulker (ou une boîte de shulker), donc l'End. Le reste de chaque recette est celui du mod.
  - Vol : les quatre jetpacks de Stuff 'N Additions. Create Jetpack exige déjà une élytre par défaut.
  - Create Nuclear : le contrôleur du réacteur.
  - Occultism : le puits de mine dimensionnel (minerai infini) et le contrôleur de stockage sans fil.
  - Create Aeronautics (écrit le 21 décembre 2026, pas encore testé en jeu) : les recettes de ce qui fait décoller n'existent pas avant le palier 4, soit les deux roulements d'hélice, les trois hélices, le brûleur réglable, l'évent à vapeur et le mélange de lévitite. L'assembleur physique et les véhicules terrestres restent libres dès le début.
- **Espacement des structures** (`config/sparsestructures.json5`) : toutes les structures sont trois fois plus rares (deux fois jugé insuffisant au test du 21 décembre 2026), sauf celles qui abritent un boss porteur d'œil, qui gardent leur espacement d'origine. Twilight Forest (Hydra), l'Undergarden (Forgotten Guardian) et les boss vanilla ne sont pas concernés par ce réglage.
- **Carte de FTB Chunks** : rien à faire, elle se désactive seule quand Xaero est présent.

## Système de paliers (vérifié en jeu le 21 décembre 2026, en solo et sur serveur dédié)

Fichier : `kubejs/server_scripts/mugsmp/paliers.js`. Les paliers sont communs à tout le serveur.

**Un palier s'ouvre quand deux conditions sont réunies :**
1. les boss requis ont été vaincus, par n'importe quel joueur ;
2. un administrateur lance `/palier ouvrir`. C'est le moment de la cérémonie.

Aucune date n'est imposée : le rythme est celui que les administrateurs choisissent.

| Palier | Boss requis | Dimensions qui s'ouvrent |
|---|---|---|
| 2 | Ferrous Wroughtnaut **et** Frostmaw | Nether, Twilight Forest, Bumblezone |
| 3 | Ignis **et** Netherite Monstrosity | Undergarden, Deeper and Darker, et l'End (si le portail a ses douze yeux) |
| 4 | Ender Dragon | Aether, Eternal Starlight |

**Les seize yeux de l'End**

Le portail (End Remastered) demande douze yeux différents sur seize. Chaque œil est unique sur le serveur : il tombe une seule fois, à la première victoire sur son boss. Il ne se fabrique pas, ne se trouve dans aucun coffre et ne s'achète pas.

| Boss | Œil | Boss | Œil |
|---|---|---|---|
| Ferrous Wroughtnaut | Lost Eye | Void Blossom | Exotic Eye |
| Frostmaw | Cold Eye | Nether Gauntlet | Corrupted Eye |
| Ignis | Nether Eye | Hydra | Rogue Eye |
| Netherite Monstrosity | Cursed Eye | The Dead King | Evil Eye |
| Wither | Wither Eye | The Leviathan | Black Eye |
| Elder Guardian | Guardian Eye | Ancient Remnant | Old Eye |
| Invoker | Magical Eye | The Harbinger | Witch Eye |
| Night Lich | Undead Eye | Forgotten Guardian | Cryptic Eye |

Un œil au sol ne disparaît pas avec le temps et résiste au feu, à la lave et aux explosions. Il ne casse plus quand on le retire du portail. Il n'est **pas** protégé contre le vide, ni contre un joueur qui quitte le serveur en le gardant : pour ces cas, un administrateur peut le redonner avec `/palier oeil <nom>`.

**Ce que chaque palier débloque, en plus des dimensions** (ajouté le 21 décembre 2026, logique testée hors jeu, pas encore en jeu)

Pour chaque mod, c'est la machine d'entrée qui est verrouillée : sa recette n'existe pas tant que le palier est fermé, et revient à l'ouverture.

| Voie | Palier 2 | Palier 3 |
|---|---|---|
| Tech | The Factory Must Grow (four à coke, haut fourneau), Crafts & Additions (alternateur, moteur électrique, bobine Tesla, accumulateur) | Diesel Generators (moteurs, distillation, chevalet de pompage), Create: New Age (bobines, énergiseurs, moteurs, réacteur), Big Cannons (affûts, atelier, foreuse, sable de moulage), Ore Excavation (foreuse, extracteur) |
| Magie | Iron's Spells (enclume arcanique), Malum (établi runique), Occultism (craies dorée et violette) | Psi (CAD d'ébène et d'ivoire), Occultism (craies rouge, arc-en-ciel et du vide), Malum (plomb malin et étain malin) |
| Équipement | Apotheosis (table de reforge, table de taille des gemmes) | Apotheosis (table d'augmentation, sceau d'amélioration), Modular Golems (grand golem de métal) |

Verrous naturels du palier 1, vérifiés dans les fichiers des mods : le laiton de Create ne se fait qu'au mélangeur chauffé, donc avec un blaze, et un bâton de blaze seul n'y suffit pas. Des coffres de surface en contiennent quand même (Fonderie de When Dungeons Arise, tour du pyromancien d'Iron's Spells) : ils en sont retirés tant que le palier 2 est fermé, pour garder l'alchimie derrière le Nether. Le netherite, lui, traînait dans des coffres de surface (When Dungeons Arise, The Graveyard, Goety, Iron's Spells, Dungeons and Taverns) : il en est retiré tant que le palier 2 est fermé. Deux structures de surface font apparaître des blazes (la Fonderie de When Dungeons Arise et les sanctuaires de combat de Dungeons and Taverns, trouvés en fouillant les 10 661 fichiers de structures du pack) : aucun blaze n'apparaît donc avant le palier 2, où que ce soit (écrit le 21 décembre 2026, pas encore testé en jeu). Le quartz, lui, n'est pas accessible au palier 1 autrement que par le butin : broyer la diorite demande des roues de broyage, qui demandent des fabricateurs mécaniques, donc du laiton. Les tubes électroniques arrivent donc avec le palier 2 (corrigé le 21 décembre 2026 après lecture des recettes).

**Commandes**
- `/palier` : tout le monde voit le palier actuel, le nombre d'yeux obtenus, les boss qui en portent encore un et ce qu'il manque pour le palier suivant.
- `/palier ouvrir` : administrateurs, refuse s'il manque un boss.
- `/palier forcer` : administrateurs, ouvre sans vérifier.
- `/palier oeil <nom>` : administrateurs, redonne un œil perdu (par exemple `/palier oeil cold_eye`).

**Ce que le système ne fait pas encore**
- Tongbi, the Sculptor et Umvuthi ne sont pas requis. À garder comme défis facultatifs.
- Explorer's Compass reste fabricable dès le début, pour pouvoir trouver les structures des boss. Les structures secrètes devront en être exclues quand elles seront définies.

L'état du serveur est écrit dans `kubejs/config/mugsmp-etat.json`, qui n'est pas livré avec le pack.

## Équilibrage des boss (écrit le 21 décembre 2026, logique testée hors jeu, pas encore en jeu)

Script : `kubejs/server_scripts/mugsmp/combat.js`. Il s'applique aux 17 boss suivis par les paliers, et tous les chiffres se règlent en tête du script.

- **Groupe** : la vie d'un boss grandit de 50 % de sa vie de base par joueur présent au-delà du premier, dans un rayon de 64 blocs, jusqu'à 12 joueurs (vie multipliée par 6,5). Le groupe retenu est le plus grand vu pendant le combat et ne redescend pas. Les joueurs en créatif ou en spectateur ne comptent pas.
- **Plafond par coup** : un coup ne retire jamais plus de 6 % de la vie de base du boss, quel que soit l'équipement. Seul, il faut donc au moins 17 coups ; à douze, au moins 109. Cataclysm applique déjà un plafond du même ordre à ses propres boss. `/kill` n'est pas plafonné.
- **Retard** : un boss affronté après le palier où il est prévu inflige 25 % de dégâts en plus par palier de retard. Paliers prévus : 1 pour les boss du monde de base (Wroughtnaut, Frostmaw, Elder Guardian, Invoker, Night Lich, Void Blossom, Dead King, Leviathan, Ancient Remnant, Harbinger), 2 pour ceux du Nether et de Twilight Forest (Ignis, Netherite Monstrosity, Wither, Nether Gauntlet, Hydra), 3 pour le Forgotten Guardian et l'Ender Dragon.

Conséquence à connaître : les explosions de lits contre l'Ender Dragon sont plafonnées comme le reste.

## Apotheosis et élytre (écrit le 21 décembre 2026, logique testée hors jeu, pas encore en jeu)

**Niveaux de monde d'Apotheosis.** Script : `kubejs/server_scripts/mugsmp/apotheosis.js`. Dans Apotheosis, chaque joueur monte son propre niveau de monde, qui décide de la rareté du butin à affixes et de la force des créatures. Le palier du serveur fixe le niveau le plus haut qu'un joueur peut activer :

| Palier du serveur | Niveau de monde maximal |
|---|---|
| 1 | frontier |
| 2 | ascent |
| 3 | summit |
| 4 | pinnacle |

Un joueur qui active un niveau trop haut est ramené au niveau permis dans les cinq secondes, avec un message. Ses succès Apotheosis restent acquis : il remonte dès que le palier suivant s'ouvre. Si le script n'arrive pas à lire le niveau d'un joueur, il se désactive et l'écrit dans le journal du serveur, sans rien casser.

**Élytre.** Elle était censée attendre le palier 4, mais rien ne l'empêchait : on la trouve dès l'End (palier 3), dans les vaisseaux et dans plusieurs coffres, et l'élytre de Silent Gear se fabriquait sans élytre. Désormais, avant le palier 4 :
- aucune élytre ne se porte, celles des mods comprises (BetterEnd, Cataclysm, Deeper and Darker, Silent Gear) : elle est retirée du torse et rendue dans l'inventaire, avec un message ;
- rien ne se fabrique avec une élytre (Create Jetpack, ailes d'Icarus, élytres améliorées) ;
- le plan et le gabarit d'élytre de Silent Gear ne se fabriquent pas.

Ajouté le 22 décembre 2026 :
- l'élytre de Silent Gear ne se porte plus dans l'emplacement d'accessoire « dos », qui échappait au contrôle du torse ;
- la potion de vol d'Apothic Attributes, qui se brasse dès l'End, n'a aucun effet avant le palier 4.

**Modular Golems.** Le verrou du palier 3 portait sur le gabarit commun, ce qui fermait tout le mod. Il porte maintenant sur le corps du grand golem de métal : chiens et humanoïdes sont accessibles dès le palier 1.

## Livre de quêtes (structure écrite le 22 décembre 2026, textes à rédiger, pas encore ouvert en jeu)

42 chapitres, 2 424 quêtes, un chapitre par mod ou par famille de mods, rangés en six groupes : Pour commencer, Le serveur, Voie tech, Voie magie, Voie aventure, Voie artisan. Chaque quête a son icône.

- **Structure** : `quetes/structure/<chapitre>.json` (quêtes, objets demandés, dépendances, positions, icônes). Format décrit dans `quetes/FORMAT.md`.
- **Textes** : `quetes/textes/<chapitre>.txt`. Titres, sous-titres et descriptions, à rédiger à la main. Une section par quête ; en commentaire, ce que la quête demande et une note tirée des fichiers du mod. Les titres actuels sont provisoires et les descriptions sont vides.
- Après une modification : `python tools/build_quests.py`, qui écrit `config/ftbquests/quests/`. Ce qui est déjà rédigé est gardé, et la progression des joueurs aussi. `--verifier` liste seulement les erreurs.
- Les quêtes d'une voie qui demandent un palier dépendent de la quête « Palier 2 », « Palier 3 » ou « Palier 4 ». Ces trois quêtes ne se valident pas à la main : le script des paliers les valide pour tous les joueurs connectés à l'ouverture, et à la connexion pour les autres.
- Les tâches « au choix » (meubles, voiles, sièges…) acceptent tous les bois ou toutes les couleurs. Elles demandent le mod FTB Filter System.
- Les longues lignes de dépendance sont masquées et réapparaissent au survol de la quête.
- Les récompenses ne sont que de l'expérience, pour que le livre guide sans donner d'avance.
- Les textes sont enregistrés comme langue par défaut du livre : ils s'affichent quelle que soit la langue du jeu.
- `quetes/brouillon-claude.txt` contient un premier jet de textes de l'ancienne version. Le générateur ne le lit pas.

À vérifier au premier lancement : que le livre s'ouvre sans erreur, la mise en page de chaque chapitre, et qu'une tâche « au choix » se valide.

## Armes uniques (vérifié sur serveur dédié le 21 décembre 2026)

Script : `kubejs/server_scripts/mugsmp/uniques.js`. Config : `config/simplyswords/loot.toml`.

- Les 40 armes uniques de Simply Swords que le mod distribuait en butin n'existent chacune qu'en un seul exemplaire sur le serveur.
- Elles ne se trouvent plus dans les coffres, sur les créatures ni dans les « Contained Remnants » (désactivés).
- À chaque victoire sur l'un des 17 boss suivis par les paliers, il y a 10 % de chance qu'une arme unique pas encore sortie tombe. Elle est annoncée à tout le serveur.
- Une arme au sol ne disparaît pas et ne craint ni le feu, ni la lave, ni les explosions. Elle n'est pas protégée contre le vide.
- `/uniques` liste les armes déjà sorties. L'état est gardé dans `kubejs/config/mugsmp-uniques.json`.
- Les armes propres à chaque boss (Cataclysm, Mowzie's Mobs, etc.) ne sont pas concernées.
