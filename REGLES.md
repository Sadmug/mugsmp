# MugSMP Saison 3 — règles spéciales

Règles mises de côté pendant qu'on travaille sur le contenu du pack. Rien ici n'est encore appliqué dans les configs. Les points non validés sont marqués **(proposition)**.

## Freins au rush

- **End** : End Remastered, yeux répartis sur des structures et des boss différents. Objectif de serveur.
- **Villageois** : échanges rééquilibrés (datapack officiel « trade rebalance »), Mending rare.
- **Vol** (validé) : réservé aux derniers paliers. Create Jetpack et le jetpack de Stuff 'N Additions sont verrouillés au palier 4, comme l'élytre, les ailes d'Icarus et Aeronautics. Immersive Aircraft est retiré. Small Ships et les trains servent de transport avant ça.
- **Explorer's Compass** (validé) : débloqué par la progression (palier à fixer), et les structures secrètes et arènes de boss en sont exclues.
- **Minicarte** (validé) : le radar de Xaero ne montre pas les autres joueurs, sauf les alliés de la même équipe.
- **Créatures et boss** (validé) : vie et dégâts recalés par palier, pour que les boss des mods « vanilla » ne fondent pas face à l'équipement avancé.
- **Occultism** (validé) : les esprits mineurs (minerai infini) et le stockage sans fil sont verrouillés au palier 4. Le reste du mod est ouvert.
- **Événements de monde** (validé, pas encore appliqué) : les lunes de sang d'Enhanced Celestials ne commencent qu'au palier 2. Le mod n'a pas généré de fichier de config, il faudra trouver comment le piloter.
- **Chargement permanent de zones** (validé) : uniquement par FTB Chunks, avec une petite limite par équipe (nombre à fixer).
- **Carry On** (validé) : laissé tel quel, sans restriction.
- **Minage en veine** (validé) : FTB Ultimine limité à 16 blocs.
- **Générateurs de monstres** (proposition) : déplacement des générateurs d'Apotheosis restreint.
- **Waystones** (validé) : seulement les pierres trouvées dans le monde, pas de fabrication, coût en expérience selon la distance. Les trains, avions et bateaux gardent leur intérêt.
- **Ressources infinies** : Create Ore Excavation et générateurs de pierre repoussés au palier 4.
- **Apotheosis** : butin puissant calé sur les paliers, pas disponible dès le début.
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
- Aucune quête ne mentionne ces mods. Les indices restent à écrire.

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
  - Pas encore traité : Create Aeronautics.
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

**Commandes**
- `/palier` : tout le monde voit le palier actuel, le nombre d'yeux obtenus, les boss qui en portent encore un et ce qu'il manque pour le palier suivant.
- `/palier ouvrir` : administrateurs, refuse s'il manque un boss.
- `/palier forcer` : administrateurs, ouvre sans vérifier.
- `/palier oeil <nom>` : administrateurs, redonne un œil perdu (par exemple `/palier oeil cold_eye`).

**Ce que le système ne fait pas encore**
- Aucune recette n'est rattachée aux paliers 2 et 3 : pour l'instant ils n'ouvrent que des dimensions. La liste `MUGSMP_RECETTES` du script est prête à en recevoir.
- Tongbi, the Sculptor et Umvuthi ne sont pas requis. À garder comme défis facultatifs.
- Explorer's Compass reste fabricable dès le début, pour pouvoir trouver les structures des boss. Les structures secrètes devront en être exclues quand elles seront définies.

L'état du serveur est écrit dans `kubejs/config/mugsmp-etat.json`, qui n'est pas livré avec le pack.

## Armes uniques (vérifié sur serveur dédié le 21 décembre 2026)

Script : `kubejs/server_scripts/mugsmp/uniques.js`. Config : `config/simplyswords/loot.toml`.

- Les 40 armes uniques de Simply Swords que le mod distribuait en butin n'existent chacune qu'en un seul exemplaire sur le serveur.
- Elles ne se trouvent plus dans les coffres, sur les créatures ni dans les « Contained Remnants » (désactivés).
- À chaque victoire sur l'un des 17 boss suivis par les paliers, il y a 10 % de chance qu'une arme unique pas encore sortie tombe. Elle est annoncée à tout le serveur.
- Une arme au sol ne disparaît pas et ne craint ni le feu, ni la lave, ni les explosions. Elle n'est pas protégée contre le vide.
- `/uniques` liste les armes déjà sorties. L'état est gardé dans `kubejs/config/mugsmp-uniques.json`.
- Les armes propres à chaque boss (Cataclysm, Mowzie's Mobs, etc.) ne sont pas concernées.
