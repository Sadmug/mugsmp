# MugSMP Saison 3 — règles spéciales

Règles mises de côté pendant qu'on travaille sur le contenu du pack. Rien ici n'est encore appliqué dans les configs. Les points non validés sont marqués **(proposition)**.

## Freins au rush

- **End** : End Remastered, yeux répartis sur des structures et des boss différents. Objectif de serveur.
- **Villageois** (validé) : ils vendent Mending, comme dans le jeu de base. Le datapack officiel « trade rebalance » n'est pas activé : il se choisit à la création du monde.
- **Vol** (validé) : réservé aux derniers paliers. Create Jetpack et le jetpack de Stuff 'N Additions sont verrouillés au palier 4, comme l'élytre, les ailes d'Icarus et Aeronautics. Immersive Aircraft est retiré. Small Ships et les trains servent de transport avant ça.
- **Explorer's Compass** (validé) : fabricable dès le palier 1 mais très cher : 4 blocs de diamant, 4 blocs d'émeraude et une boussole de récupération (`boussole.js`). Les structures des mods secrets en sont exclues (`config/explorerscompass-common.toml`).
- **Minicarte** (validé) : le radar de Xaero ne montre pas les autres joueurs, sauf les alliés de la même équipe.
- **Créatures et boss** (validé) : vie et dégâts recalés par palier, pour que les boss des mods « vanilla » ne fondent pas face à l'équipement avancé. Appliqué aux 17 boss suivis, voir « Équilibrage des boss » plus bas. Les créatures ordinaires suivent aussi les paliers, voir « Créatures ordinaires ».
- **Occultism** (validé) : les esprits mineurs (minerai infini) et le stockage sans fil sont verrouillés au palier 4. Le reste du mod est ouvert.
- **Tom's Simple Storage** (29 décembre 2026, pas encore testé en jeu) : ouvert, mais ses consoles demandent du quartz et de la glowstone, donc le Nether (palier 2). C'est l'étape avant le réseau d'Applied Energistics 2 (palier 3). La console à distance simple (16 blocs) est libre. La console à distance avancée et la liaison de deux bases par balise attendent le palier 4, comme les autres stockages à distance (`MUGSMP_RECETTES` et `mugsmpLiaisons` dans `paliers.js`). Avant ce palier, l'infobulle du connecteur de câble parle quand même des balises. Touche : Alt+T ouvre la console avancée.
- **DeepNull Reforged** : ouvert, sauf le niveau émeraude (stockage presque infini), au palier 3, et l'amélioration Ender (contenu partagé à distance), au palier 4 comme le stockage sans fil d'Occultism.
- **Événements de monde** (validé, écrit le 21 décembre 2026, pas encore testé en jeu) : les lunes spéciales d'Enhanced Celestials 2 ne commencent qu'au palier 2. Le mod ne permet pas de savoir depuis un script quelle lune est en cours, donc le report touche toutes les lunes spéciales, pas seulement la lune de sang : tant que le palier 2 est fermé, le script des paliers remet une lune normale toutes les secondes pendant la nuit, avec la commande du mod `/enhancedcelestials2core setLunarEvent`. À surveiller au premier test : un message de lune dans le chat malgré le report.
- **Chargement permanent de zones** (validé) : uniquement par FTB Chunks, avec une petite limite par équipe (9 chunks par équipe, 200 chunks revendiqués au plus ; `config/ftbchunks-world.snbt`).
- **Monstres par palier** (demandé le 25 décembre 2026) : au palier 1, seuls les monstres du jeu de base apparaissent tout seuls, avec leurs variantes de creepers et d'endermen, et le nécromancien d'Iron's Spells, dont les mages débutants ont besoin. Le reste arrive par vagues :
  - palier 2 : zombies et squelettes de Rotten Creatures, goules de The Graveyard, kobolds, foliaaths, sorciers et leurs créatures ;
  - palier 3 : mutants (zombie, squelette, creeper), cauchemars, basilics, nagas, Quake, Dead Beard ;
  - palier 4 : Mutant Enderman, faucheuses, drakes.

  Un monstre bloqué laisse sa place à un autre : il y en a autant la nuit. Donjons, générateurs, raids et boss ne changent pas. La liste est dans `MUGSMP_APPARITIONS` (`kubejs/server_scripts/mugsmp/paliers.js`) et s'applique dès l'ouverture d'un palier, sans redémarrage.
- **Table d'enchantement par palier** (demandé le 25 décembre 2026) : puissance 45 au plus au palier 1, 65 au palier 2, 80 au palier 3, 100 au palier 4. Les bibliothèques plus fortes ne se fabriquent pas avant (`MUGSMP_RECETTES`), et comme les autres recettes elles arrivent au redémarrage qui suit l'ouverture.
- **Carry On** (validé) : version 2.2.8, qui ne double plus les créatures portées. Ne se portent pas (`config/carryon-common.toml`) : les blocs des engins volants (Create Aeronautics, Offroad, Sable), comme le mod le prévoit ; les blocs et créatures qui s'utilisent déjà accroupi à main vide, comme la radio, parce que Carry On prenait le geste à leur place ; les boutiques Numismatics, les coffres à butin et les machines TFMG.
- **Réempaqueteur de Create** (validé) : il ne sort plus que les colis de fabrication complets. S'il manque un ingrédient, les objets reçus repartent dans un colis ordinaire (`mugsmp-correctif`).
- **Boss d'exploration** (validé) : les six boss de Legendary Monsters se font dans n'importe quel ordre, après la boussole.
- **Minage en veine** (validé) : FTB Ultimine limité à 16 blocs.
- **Générateurs de monstres** (proposition) : déplacement des générateurs d'Apotheosis restreint.
- **Waystones** (validé) : seulement les pierres trouvées dans le monde, pas de fabrication, coût en expérience selon la distance. Les trains, avions et bateaux gardent leur intérêt.
- **Téléporteurs de Silent's Gems** (validé) : gardés, mais verrouillés. Leurs recettes s'ouvrent au palier 4, en même temps que le vol.
- **Ressources infinies** : Create Ore Excavation s'ouvre au palier 3 (grille des paliers). Les générateurs de pierre ne sont pas limités.
- **Apotheosis** : butin puissant calé sur les paliers, pas disponible dès le début. Appliqué par le plafond des niveaux de monde, voir « Apotheosis et élytre » plus bas.
- **Bordure du monde** : abandonnée (22 décembre 2026).

## Mekanism et Applied Energistics 2 (écrit le 29 décembre 2026, logique testée hors jeu, pas encore en jeu)

**Ce que chaque palier ouvre**

| Mod | Palier 2 | Palier 3 | Palier 4 |
|---|---|---|---|
| Mekanism | Infuseur métallurgique, câbles et tuyaux de base, chauffage, éolienne, petit panneau solaire | Broyeur, enrichissement, purification, usines, améliorations, désintégrateur, cubes d'énergie et réservoirs avancés | Minerais ×4 et ×5, téléporteur, stockage quantique (QIO), mineur numérique, jetpack, MekaSuit, Meka-Tool, fission, turbine, fusion, antimatière |
| Applied Energistics 2 | Quartz certus, presses, processeurs, chargeur, câbles | Le réseau : contrôleur, disques, terminaux, fabrication automatique, flux et ponts vers Create | Sans fil, anneaux quantiques, stockage spatial, ExtendedAE, AdvancedAE, MEGA Cells et cellules de 256k et plus |

**Ce qui est bridé**
- **Chargement de zones** : l'ancre spatiale d'AE2, l'ancre et le stabilisateur dimensionnel de Mekanism ne se fabriquent pas, pour garder la limite de 9 chunks par équipe de FTB Chunks.
- **Boss** : une mort au laser de Mekanism ne compte pas pour le butin unique ni pour l'œil. Il faut combattre.
- **Duels** : refusés avec une MekaSuit, une armure quantique ou une armure de Draconic Evolution, et déclarés nuls si on l'enfile en route.
- **Vol** : jetpacks, MekaSuit et plastron quantique se retirent tout seuls avant le palier 4, comme l'élytre.
- **Mineur numérique** : il ne prend ni les coffres et barils, ni les boutiques Numismatics, ni les machines d'AE2, ni les générateurs de monstres. **Plan d'annihilation** : ni les boutiques Numismatics, ni les coffres personnels de Mekanism. **Carton** : ni les boutiques, ni les générateurs de monstres, ni les citernes et coffres à plusieurs blocs (leur contenu se dupliquait).
- **Machines d'AE2** : ni piston, ni boîte en carton, ni véhicule. Celles de Mekanism voyagent sur un véhicule d'Aeronautics, sauf le mineur numérique et quelques grandes machines.
- **Énergie** : éolienne à 60 FE par tick au plus, générateur biologique à 40, éthylène trente-cinq fois moins riche, convertisseur de TFMG trente-cinq fois moins généreux (il donnait du courant infini avec un moteur électrique), énergie cinétique vers AE2 au même prix qu'un moteur électrique.
- **Accélérateur de croissance d'AE2** : seulement les cristaux, plus les cultures.

**Commandes utiles aux opérateurs**
- `/mek radiation removeAll` : enlève toute la radiation après un accident de réacteur. `/mek radiation heal <joueurs>` soigne les joueurs.
- Un opérateur voit et ouvre les machines privées de Mekanism des autres joueurs.

**Minerais** : l'osmium, l'étain, le fluor et les météorites n'apparaissent que dans les chunks créés après la mise à jour. Mekanism sait en ajouter aux anciens, mais il remplace aussi la pierre, le granite et l'ardoise des constructions déjà posées : c'est coupé. Pour l'activer, il faut le décider **avant** le premier démarrage avec Mekanism (`config/Mekanism/world.toml` : `enableRegeneration = true` et `userWorldGenVersion = 1`, après une sauvegarde) ; plus tard, les nouvelles zones auraient leurs minerais en double.

## EvilCraft et Chance Cubes (écrit le 29 décembre 2026, pas encore testé en jeu)

**Ce qui attend un palier**
- Palier 3, EvilCraft : la troisième promesse (elle ouvre les infusions les plus fortes, dont le garmonbozia et les têtes de wither), la potentia chargée, les deux masses, le bâton du nécromancien, le four spirituel et le réanimateur d'esprits.
- Palier 4, EvilCraft : l'assemblage du balai volant. Un balai trouvé dans un coffre fait descendre son pilote tant que le palier est fermé.

**Ce qui est bridé**
- **Boss** : l'esprit d'un boss ne s'enferme pas dans une boîte d'EvilCraft (`config/evilcraft-common.toml`), sinon le four spirituel donnerait son butin sans fin.
- **Statistiques** : EvilCraft et Chance Cubes n'envoient rien à leurs auteurs.

**Chance Cubes**
- Coupées (`config/chancecubes/global_rewards.json`) : étoile du Nether, balise, équipement divin, bedrock, inventaire vidé ou piégé, cube géant offert, et les cubes géants qui effacent ou transforment toute une zone (retournement de chunk, infection, village, manoir, biodôme, arène de balises).
- Gardées : mini-jeux, énigmes, pluies d'objets, pièges, TNT, bombe, vrai Wither (une fois sur dix). **Un cube peut casser des blocs** : on l'ouvre loin des bases.
- Objets et liquides au hasard : seulement ceux du jeu de base, de Farmer's Delight, de Handcrafted et de Supplementaries, sans les objets avancés (`kubejs/server_scripts/mugsmp/cubes.js`).
- Cubes naturels : un chunk sur 200 en surface (100 dans le mod) et un filon tous les 4 chunks (16 par chunk dans le mod).

**À savoir**
- Minerai sombre, temples sombres et cubes naturels n'apparaissent que dans les chunks jamais générés.
- Un temple sombre utilisé abîme peu à peu le biome autour de lui.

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
- Aucune quête ne mentionne ces mods : le chapitre « Voie magie » dit seulement que d'autres savoirs existent. Des pages d'indices se trouvent dans des coffres ordinaires (`indices.js`, 4 % par coffre). Leurs textes sont un premier jet, à réécrire par les responsables.

## Règles de serveur

- **Téléportation** (validé) : `/tpa` autorisé. `/home` autorisé avec un seul point par joueur et un temps de recharge. `/spawn` et `/rtp` autorisés toutes les minutes ; `/rtp` envoie entre 500 et 5 000 blocs du centre du monde (coordonnées 0, 0). `/back` est désactivé.
- **Mort** (validé) : une tombe GraveStone garde l'inventaire. Seul son propriétaire peut l'ouvrir.
- **Create Nuclear** (validé) : verrouillé au palier 4.
- **Armes légendaires (proposition)** : jamais fabricables, seulement sur des boss ou en donjon.
- **PvP** (validé) : activé partout et entre tous les joueurs, sans choix par équipe.
- **Terrains et grief** (validé) : on peut revendiquer des chunks (200 par équipe, dont 9 chargés en permanence), mais ils ne sont pas protégés : casser, ouvrir et exploser reste possible chez les autres (`disable_protection: true`). GriefLogger garde la trace de ce qui est cassé.
- `/home` : 30 minutes de recharge.

## Fluidité

- **Fichiers d'état** (`kubejs/config/mugsmp-*.json`) : lus une seule fois, puis gardés en mémoire. Ne les modifier que serveur arrêté, sinon le changement est ignoré puis effacé.
- **Vérifications par joueur** (armes légendaires, niveau de monde) : réparties sur cinq secondes au lieu de tomber sur le même instant pour tout le monde.
- **Zone de boss d'un contrat** : cherchée au démarrage du serveur, pas pendant la partie.
- **Dynamic FPS** (`config/dynamic_fps.json`) : 30 images par seconde en arrière-plan et 15 fenêtre réduite. D'origine, le mod descend à 1 et 0. C'est peut-être ce qui a allongé un lancement à 251 secondes le 24 décembre (environ 120 d'habitude) : à vérifier.
- **Barres de vie** (`config/tslatentitystatus-client.toml`) : suivies à 32 blocs au lieu de 64.

## Mémoire

- Minimum réel : 16 Go. Un PC de 8 Go lance le pack avec 5 Go alloués, mais par à-coups. Réglages par PC dans README.md.
- Chargement à la demande de ModernFix activé dans `config/modernfix-mixins.properties`. À vérifier au premier lancement avec Connected Glass et Chipped.
- Mesures du 21 décembre 2026, 5 Go alloués, mémoire encore occupée après nettoyage :
  - en solo avant retraits : 4,5 Go, un gel d'une seconde toutes les 2 à 4 minutes ;
  - en solo après retrait des Diagonal et de Forgematica : 4,0 Go, un gel toutes les 5 minutes ;
  - client seul connecté au serveur dédié (28 minutes) : 3,6 Go, un seul gel d'une seconde.
  Conclusion : 5 Go suffisent en multijoueur ; le solo reste trop juste à 5 Go.
- Yuushya Townscape 2.2.3 ajouté le 22 décembre 2026 à la demande des responsables : environ 5 800 blocs et 19 000 modèles, donc à mesurer sur un PC de 8 Go avant l'ouverture.
- Retirés pour la mémoire : Every Compat, Woodworks. Gardés malgré leur coût : tous les Macaw's, Chipped. Rechiseled retiré le 29 décembre 2026. Diagonal Fences/Walls/Windows et Forgematica retirés le 21 décembre 2026 après mesure (voir AJOUTS.md).
- Premier test à 5 Go (20 décembre 2026) : le jeu atteint le menu, mais la création d'un monde sature la mémoire. WorldEdit retiré pour cette raison. Si ça ne suffit pas, le suivant sur la liste est Diagonal Walls : il crée une copie à 1024 états de chaque mur de chaque mod.

## Appliqué dans les configs (21 décembre 2026, pas encore vérifié en jeu)

- **Téléportation** (`config/ftbessentials.snbt`) : `/home` limité à un point, recharge de 30 minutes ; `/tpa`, `/spawn` et `/rtp` avec 60 secondes de recharge ; 5 secondes d'attente partout ; `/back` et `/playerspawn` désactivés. Avant le 22 décembre 2026, ce fichier était dans `defaultconfigs/`, que le mod ne lit qu'à la première installation : les règles ne s'appliquaient pas ailleurs.
- **Waystones** (`kubejs/server_scripts/mugsmp/waystones.js`) : toutes les recettes du mod sont retirées. Le coût en expérience selon la distance est le réglage par défaut du mod (1 niveau par 100 blocs, 27 au plus).
- **Dimensional Doors** (`config/dimdoors-config.json5`) : failles et portails naturels interdits dans les neuf dimensions du pack. L'accès caché passe par les lots de `secrets.js`.
- **Minicarte** (`config/xaero/minimap/default_radar_categories_server.json`) : les joueurs des autres équipes ne s'affichent plus sur le radar. À vérifier en multijoueur, y compris que les alliés FTB Teams restent visibles.
- **FTB Ultimine** (`config/ftbultimine-server.snbt`) : 16 blocs au plus par action, au lieu de 64.
- **Matériaux unifiés** (`config/almostunified/`) : un seul objet par matériau en double, choisi dans cet ordre : vanilla, Create, Crafts & Additions, The Factory Must Grow, Silent's Gems, Silent Gear, Occultism, puis les autres. Concernés : acier, fonte, plomb, bronze, argent, rubis, salpêtre, plaques de zinc et d'alliage, fils de cuivre, tiges de fer, pépites de cuivre, poudres d'obsidienne et de perle de l'Ender, graines de lin, pâte à pain. Les minerais en double ne sont générés qu'une fois, et les minerais lâchent l'objet unifié. Laissés à part exprès : les minerais propres à chaque dimension, les bâtons des autres bois, et les quartz de Malum et d'Eternal Starlight.
- **Monstres de quête trop rares** (validé) : la Mère du labyrinthe remplace 1 baudroie sur 20 au lieu de 1 sur 200 (`config/obscuria/aquamirae-common.toml`), et Dead Beard a un poids d'apparition de 10 au lieu de 1 (`config/rottencreatures-common.toml`).
- **Maïs** (fusion validée le 25 décembre 2026) : l'épi, les graines et le pop-corn sont ceux de Corn Delight, et servent dans les recettes des deux mods. Le maïs sauvage de Cultural Delights pousse encore, mais donne les mêmes graines. Les plats restent distincts, y compris les deux tortillas : 3 épis et un seau d'eau donnent l'une ou l'autre pâte, au choix sur l'établi.
- **Palier 4 par les matériaux de l'End** (`kubejs/server_scripts/mugsmp/palier4.js`) : ces recettes exigent désormais une carapace de shulker (ou une boîte de shulker), donc l'End. Le reste de chaque recette est celui du mod.
  - Vol : les quatre jetpacks de Stuff 'N Additions. Create Jetpack exige déjà une élytre par défaut.
  - Create Nuclear : le contrôleur du réacteur.
  - Occultism : le puits de mine dimensionnel (minerai infini) et le contrôleur de stockage sans fil.
  - Create Aeronautics (écrit le 21 décembre 2026, pas encore testé en jeu) : les recettes de ce qui fait décoller n'existent pas avant le palier 4, soit les deux roulements d'hélice, les trois hélices, le brûleur réglable, l'évent à vapeur et le mélange de lévitite. L'assembleur physique et les véhicules terrestres restent libres dès le début.
- **Espacement des structures** (`config/sparsestructures.json5`) : toutes les structures sont 2,5 fois plus espacées que prévu par leur mod, et les villages 1,8 fois (trois et deux jusqu'au 29 décembre 2026, soit environ 40 % de structures et 20 % de villages en plus), sauf celles qui abritent un boss porteur d'œil, qui gardent leur espacement d'origine. Twilight Forest (Hydra), l'Undergarden (Forgotten Guardian) et les boss vanilla ne sont pas concernés par ce réglage.
- **Chevauchement des structures** (`config/structurify.json`, écrit le 22 décembre 2026, pas encore testé en jeu) : deux structures ne se touchent plus, avec un chunk de marge, et aucune n'apparaît à moins de 400 blocs du centre du monde (0, 0), pour laisser la place au spawn. Les autres dimensions gardent leur centre rempli. La crypte et le sanctuaire du vent de Goety, faits de plusieurs structures collées, sont exclus de la règle. Ne vaut que pour les chunks nouveaux.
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
| Tech | The Factory Must Grow (four à coke, haut fourneau), Crafts & Additions (alternateur, moteur électrique, bobine Tesla, accumulateur) | Big Cannons (affûts, atelier, foreuse, sable de moulage), Ore Excavation (foreuse, extracteur) |
| Magie | Iron's Spells (enclume arcanique), Malum (établi runique), Occultism (craies dorée et violette) | Psi (CAD d'ébène et d'ivoire), Occultism (craies rouge, arc-en-ciel et du vide), Malum (plomb malin et étain malin) |
| Équipement | Apotheosis (table de reforge, table de taille des gemmes) | Apotheosis (table d'augmentation, sceau d'amélioration), Modular Golems (grand golem de métal) |

Verrous naturels du palier 1, vérifiés dans les fichiers des mods : le laiton de Create ne se fait qu'au mélangeur chauffé, donc avec un blaze, et un bâton de blaze seul n'y suffit pas. Des coffres de surface en contiennent quand même (Fonderie de When Dungeons Arise, tour du pyromancien d'Iron's Spells) : ils en sont retirés tant que le palier 2 est fermé, pour garder l'alchimie derrière le Nether. Le netherite, lui, traînait dans des coffres de surface (When Dungeons Arise, The Graveyard, Goety, Iron's Spells, Dungeons and Taverns) : il en est retiré tant que le palier 2 est fermé. Deux structures de surface font apparaître des blazes (la Fonderie de When Dungeons Arise et les sanctuaires de combat de Dungeons and Taverns, trouvés en fouillant les 10 661 fichiers de structures du pack) : aucun blaze n'apparaît donc avant le palier 2, où que ce soit (écrit le 21 décembre 2026, pas encore testé en jeu). Le quartz, lui, n'est pas accessible au palier 1 autrement que par le butin : broyer la diorite demande des roues de broyage, qui demandent des fabricateurs mécaniques, donc du laiton. Les tubes électroniques arrivent donc avec le palier 2 (corrigé le 21 décembre 2026 après lecture des recettes).

**Commandes**
- `/palier` : tout le monde voit le palier actuel, le nombre d'yeux obtenus, les boss qui en portent encore un et ce qu'il manque pour le palier suivant, avec l'endroit où chercher chaque boss manquant.
- `/palier yeux` : tout le monde voit où trouver les boss à œil accessibles au palier actuel. Textes dans `kubejs/server_scripts/mugsmp/pistes.js`.
- **Quêtes de boss** (`quetes_boss.js`, écrit le 25 décembre 2026, pas encore testé en jeu) : quand un boss meurt, sa quête avance pour tous les joueurs à moins de 100 blocs, pas seulement pour l'équipe du dernier coup. 45 boss sont concernés.
- `/palier ouvrir` : administrateurs, refuse s'il manque un boss.
- `/palier forcer` : administrateurs, ouvre sans vérifier.
- `/palier set <1 à 4>` : administrateurs, règle le palier librement, vers le haut ou vers le bas, sans annonce ni musique. Les recettes et les coffres suivent au redémarrage ; les boss vaincus et les quêtes validées ne bougent pas.
- **Après une ouverture, redémarrer le serveur** : dimensions, quêtes et musique s'ouvrent tout de suite, mais les recettes et les coffres du palier attendent le redémarrage. Ne jamais faire `/reload` en jeu : au test du 22 décembre 2026, il a figé le serveur 152 secondes, puis JEI a gelé le jeu jusqu'à ce que Windows le ferme.
- `/palier oeil <nom>` : administrateurs, redonne un œil perdu (par exemple `/palier oeil cold_eye`).

**Ce que le système ne fait pas encore**
- Tongbi, the Sculptor et Umvuthi ne sont pas requis. À garder comme défis facultatifs.

L'état du serveur est écrit dans `kubejs/config/mugsmp-etat.json`, qui n'est pas livré avec le pack.

## Équilibrage des boss (écrit le 21 décembre 2026, logique testée hors jeu, pas encore en jeu)

Script : `kubejs/server_scripts/mugsmp/combat.js`. Il s'applique aux 17 boss suivis par les paliers, et tous les chiffres se règlent en tête du script.

- **Seul ou en petit groupe** : le premier joueur ne compte que pour 65 % de la vie de base (`MUGSMP_COMBAT_VIE_SEUL` dans `combat.js`). Un boss prévu pour 400 de vie en a 260 seul, 460 à deux et 2 060 à dix. Le boss du samedi n'est pas concerné.
- **Groupe** : la vie d'un boss grandit de 50 % de sa vie de base par joueur présent au-delà du premier, dans un rayon de 64 blocs, jusqu'à 12 joueurs (vie multipliée par 6,15). Le groupe retenu est le plus grand vu pendant le combat et ne redescend pas. Les joueurs en créatif ou en spectateur ne comptent pas.
- **Aucun plafond de dégâts** (décision du 23 décembre 2026) : ni par coup, ni par seconde. Le nôtre est retiré, ceux des mods de boss aussi (`config/cataclysm-common.toml`, `config/legendary_monsters-common.toml` et les réglages des autres mods à boss). Cataclysm limitait ses boss à une vingtaine de dégâts par coup et 13 par seconde environ, tous joueurs confondus : c'est ce qui rendait les combats de groupe interminables.
- **Armes** : les coups au corps à corps, les flèches et les tridents des joueurs font 25 % de dégâts en plus sur tout ce qui n'est pas un joueur. Le PvP et les sorts ne changent pas. Le bonus ne s'affiche pas dans l'infobulle. Réglage : `MUGSMP_COMBAT_ARMES`.
- **Retard** : un boss affronté après le palier où il est prévu inflige 25 % de dégâts en plus par palier de retard. Paliers prévus : 1 pour les boss du monde de base (Wroughtnaut, Frostmaw, Elder Guardian, Invoker, Night Lich, Void Blossom, Dead King, Leviathan, Ancient Remnant, Harbinger), 2 pour ceux du Nether et de Twilight Forest (Ignis, Netherite Monstrosity, Wither, Nether Gauntlet, Hydra), 3 pour le Forgotten Guardian et l'Ender Dragon.

Conséquence à connaître : les explosions de lits contre l'Ender Dragon font de nouveau leurs dégâts complets, comme en vanilla.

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

## Livre de quêtes (vérifié en jeu le 22 décembre 2026, sauf les trois quêtes ajoutées ensuite au chapitre Bienvenue)

42 chapitres, 2 511 quêtes, un chapitre par mod ou par famille de mods, rangés en six groupes : Pour commencer, Le serveur, Voie tech, Voie magie, Voie aventure, Voie artisan. Chaque quête a son icône.

- **Structure** : `quetes/structure/<chapitre>.json` (quêtes, objets demandés, dépendances, positions, icônes). Format décrit dans `quetes/FORMAT.md`.
- **Textes** : `quetes/textes/<chapitre>.txt`. Titres, sous-titres et descriptions, à rédiger à la main. Une section par quête ; en commentaire, ce que la quête demande et une note tirée des fichiers du mod. Toutes les quêtes ont un texte.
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

**Évolution avec les paliers** (`armes.js`, écrit le 23 décembre 2026, pas encore en jeu). Une arme légendaire se renforce toute seule dans l'inventaire de son porteur, dans les cinq secondes qui suivent l'ouverture d'un palier. Une ligne dorée sur l'arme indique son palier.

| | Palier 1 | Palier 2 | Palier 3 | Palier 4 |
|---|---|---|---|---|
| Simply Swords, niveau d'éveil sur 8 | 4 | 6 | 8 | 8 |
| Simply Swords, dégâts ajoutés | +1 | +2 | +3 | +6 |
| Arsenal, puissance | -40 % | -20 % | normale | +25 % |

- L'effet unique des armes de Simply Swords est actif dès le palier 1. Avant ce réglage, elles tombaient déjà au maximum.
- La Runic Forge marche toujours pour les gemmes et les tablettes, mais une arme ne dépasse pas le niveau de son palier : les tablettes en trop sont perdues.
- Une arme rangée dans un coffre se met à jour quand un joueur la reprend. Les boucliers d'Arsenal ne changent pas.

## Difficulté des créatures (revu le 23 décembre 2026, logique testée hors jeu, pas encore en jeu)

Script : `kubejs/server_scripts/mugsmp/creatures.js`. Deux bonus s'ajoutent :

- **Rang** du monstre, de 1 à 4 : le plus haut entre celui de son mod et celui de la dimension où il apparaît. Chaque rang au-dessus du premier donne 25 % de vie et 15 % de dégâts en plus. Rang 1 : vanilla et mods d'ambiance de l'Overworld. Rang 2 : mods de donjons et de boss, Nether, Twilight Forest, Bumblezone. Rang 3 : Undergarden, Otherside, End. Rang 4 : Aether, Eternal Starlight. La liste est en tête du script.
- **Palier** du serveur : chaque palier ouvert donne à tous les monstres 20 % de vie et 12 % de dégâts en plus.

| Monstre | Palier 1 | Palier 2 | Palier 3 | Palier 4 |
|---|---|---|---|---|
| Rang 1 (vie / dégâts) | x1 / x1 | x1,2 / x1,12 | x1,4 / x1,24 | x1,6 / x1,36 |
| Rang 2 | x1,25 / x1,15 | x1,45 / x1,27 | x1,65 / x1,39 | x1,85 / x1,51 |
| Rang 3 | | | x1,9 / x1,54 | x2,1 / x1,66 |
| Rang 4 | | | | x2,35 / x1,81 |

Les boss sont concernés, et leur vie de groupe s'applique par-dessus. Pour les 17 boss suivis, les dégâts prennent le rang et le bonus de retard, pas le bonus de palier. Le boss du samedi garde ses propres réglages. Le jeu refuse plus de 1 024 points de vie : au-delà, les coups reçus sont réduits d'autant. Apotheosis ajoute encore de l'armure selon le niveau de monde du joueur.

## Arbres de compétences (écrit le 22 décembre 2026, pas encore ouvert en jeu)

Les arbres « classes » et « armes » viennent du mod Skill Tree. Cinq arbres sont ajoutés par `tools/build_skills.py`, à relancer après une modification : mineur, bâtisseur, artisan, aventurier, mage. Chacun compte 14 compétences et 15 niveaux, et ne donne que de petits bonus. Durée visée pour en finir un : environ 35 heures d'activité, estimation à vérifier.

`competences.js` donne l'expérience des blocs posés (plafonnée par minute) et des succès des mods.

## Accueil (écrit le 22 décembre 2026, pas encore vu en jeu)

- Message de bienvenue à la première connexion : `accueil.js`.
- Kit de départ : un seul objet, un Tome akashique avec 21 livres (livre de quêtes, matériaux de Silent Gear et 19 guides). Ni nourriture, ni épée, ni bouclier, ni bottes. Les livres que les mods donnaient à part (Silent Gear, Tide, Aether) ne sont plus donnés en double. Le colis de plans de Silent Gear reste, une quête s'en sert. Réglage : `config/serilum/starterkit/kits/Default.txt`. Donné à la première connexion ; pour un joueur déjà venu : `/sk give <joueur>`. Create n'a pas de livre : ses explications sont dans le jeu (Ponder). Pas dans le tome : le guide de Silent Gear (vide) et celui de Yuushya (en chinois, et il ne charge pas). Le guide des golems ne chargeait pas non plus : les pages sur des mods absents sont masquées dans `kubejs/assets/modulargolems/`.
- La touche L ouvre le Tome akashique au lieu des succès, tant qu'il est dans l'inventaire. Cliquer un livre l'ouvre sans rien changer en main (`client_scripts/mugsmp/tome.js` et `server_scripts/mugsmp/tome.js`). Les succès restent dans le menu Échap.
- `/tome` redonne un tome perdu, une fois toutes les 30 minutes, et seulement si le joueur n'en a pas sur lui. La liste des livres est dans `server_scripts/mugsmp/tome.js` : la garder identique à celle du kit de départ.
- Boutons en haut à gauche de l'inventaire : le mode de jeu, le jour, la nuit, la pluie et les deux réglages ne s'affichent que pour les opérateurs. Les joueurs gardent équipe, quêtes, carte, claims et poubelle.
- Astuces de chargement en français : `kubejs/assets/mugsmp/tips/`.
- **Brouillard** (`config/bclib/client.json`) : le brouillard de BCLib est coupé. Il s'appliquait par erreur à l'Overworld, dès 25 % de la distance de vue, et bloquait le réglage de Sodium Extra. Chaque joueur règle donc le sien dans les options vidéo.
- **Accessoires** : un seul menu et un seul bouton, en haut à gauche du personnage (touche I pour les nouvelles installations). Accessories fait tourner le menu parce que l'Aether l'exige, et Accessories Compatibility Layer y branche tous les mods faits pour Curios. Curios reste installé, six mods ne démarrent pas sans lui, mais son menu n'est plus utilisé. Il y a deux emplacements de ceinture et trois d'anneau (`kubejs/data/mugsmp/accessories/slot/`), et Relics en ajoute un deuxième pour les pieds. Charms (25 décembre 2026) y ajoute ses charmes sans emplacement de plus : il y en a toujours deux. Ses effets forts sont verrouillés par palier (`paliers.js`), son absorption est limitée à un bouclier par minute et son charme du vent, qui plantait un serveur dédié, est neutralisé par notre correctif.
- **Reliques** (29 décembre 2026) : Reliquified Artifacts fait passer les objets d'Artifacts dans le système de Relics, avec étude, niveaux et pouvoirs. Un coffre de structure sur vingt en contient une (le mod en mettait dans un sur cinq), et un campement souterrain sur dix cache un mimic (trois sur dix avant). Réglages : `MUGSMP_RELIQUES_CHANCE` et `MUGSMP_RELIQUES_MIMICS` dans `paliers.js`. Toutes les reliques des deux mods restent trouvables, même celles qui se ressemblent. Le flamant en hélium, qui fait voler un court moment, se trouve dès le palier 1 : seule exception à la règle du vol.
- **Mouettes d'Alex's Mobs** (Correctif 1.2.35) : elles ne prennent que de la vraie nourriture. Les lunchbox, tout ce qui contient des objets et les deux viandes éternelles leur sont interdits, dans la barre comme au sol. Liste : `kubejs/data/mugsmp/tags/item/interdit_aux_mouettes.json`.
- **Boutons de l'inventaire** : retirés, les onglets au-dessus de l'inventaire, le bouton de Curios, celui de l'Aether, le bouton SOL (la liste des plats goûtés est dans le tome) et le petit bouton en double de l'armure cosmétique. Restent les attributs, les accessoires, l'armure cosmétique et le tri.
- **Montée automatique** (`config/accessible-step.json`) : on monte les blocs d'un cran sans sauter, sauf accroupi. Chaque joueur peut la couper dans les options d'accessibilité.
- Touches par défaut : `config/defaultoptions/keybindings.txt`. J ouvre les quêtes, O les compétences, P le marqueur (ping), H le menu de construction, C la roulade, X la ceinture à outils, K les pouvoirs des reliques, F6 les emotes, F7 le vocal, F8 coupe le micro, G pour parler si le micro est en appui continu. Les guides n'ont plus de touche : tout passe par le tome (L). Les réglages de mods et les outils de debug n'en ont plus non plus. Les capacités rares (armures de boss, jetpack, sac d'Occultism, carquois, radio) sont sur Alt + une lettre, pour ne plus se déclencher en même temps que le reste. Un joueur qui a déjà lancé le pack garde ses anciennes touches : Options, Contrôles, Touches, puis « Réinitialiser » lui met celles du pack.
- **Roulade** (touche C) : pendant la roulade, la caméra suit la souris et les touches de déplacement la font tourner, le mod bloquait les deux. Distance, invincibilité et recharge sont celles du mod. Réglage du virage : `MUGSMP_ROULADE_VIRAGE` dans `client_scripts/mugsmp/roulade.js`.
- **LuckPerms** (serveur seulement) : garder la version 5.4.150 (prévue pour la 1.21.4) : la 5.4.140, prévue pour la 1.21.1, empêche tout le monde d'entrer (« Invalid player data »). rien ne change tant qu'aucun droit n'est donné, les opérateurs gardent les leurs. Depuis la console du serveur : `lp creategroup modo`, `lp group modo permission set command.<commande> true`, puis `lp user <joueur> parent add modo`. FTB Ranks reste maître des délais de `/spawn` et `/rtp`.

## Vie du serveur (écrit le 22 décembre 2026, logique testée hors jeu, pas encore en jeu)

- **Argent des quêtes** : 1 dinar pour 2 points d'expérience, en plus de l'expérience. Les quêtes à simple case à cocher n'en donnent pas. Finir tout le livre rapporte environ 70 000 dinars par joueur. Réglage : `DINARS_PAR_XP` dans `tools/build_quests.py`.
- **Monnaie** : le dinar. Les pièces de Create: Numismatics s'appellent « Pièce de 1, 8, 16, 64, 512 ou 4 096 dinars » ; seul l'affichage change, les identifiants restent `numismatics:spur`, etc. Textes écrits par `tools/build_monnaie.py`.
- **Contrat de la semaine** (`contrats.js`) : un objectif commun, renouvelé le lundi, choisi parmi 34 selon le palier : industrie, cuisine, pêche ou construction, en évitant deux fois de suite le même genre. `/contrat` l'affiche, `/contrat donner` livre les objets portés, `/contrat suivant` (administrateur) en tire un autre. Chaque joueur qui a donné au moins 2 % de l'objectif reçoit 512, 1 024, 1 536 ou 2 048 dinars selon le palier du contrat, plus 40 % de la valeur de ses dons, payés même si le contrat n'est pas fini. Contrat rempli : tout le serveur apprend où se cache un boss, à 200 blocs près (`repaires.js`). Le jeu peut se figer un court instant pendant la recherche. Si le repaire est trop loin, c'est la piste écrite qui s'affiche.
- **Premières du serveur** (`exploits.js`) : 46 étapes et boss, annoncés une seule fois. Cuisiniers, pêcheurs et bâtisseurs ont les leurs, dont trois au nombre de blocs posés (5 000, 25 000 et 100 000). `/exploits` donne la liste avec les noms.
- **Pistes des boss** (`pistes.js`) : des avis de recherche dans les coffres ordinaires (donjons, mines, avant-postes, villages, épaves). 12 % par coffre pour les boss du prochain palier, 5 % pour les autres boss accessibles.
- **Musiques de palier** : interludes 2, 3 et 4, jouées à l'ouverture. `/palier musique 2` les essaie sans rien ouvrir. Déposer les trois morceaux de DM DOKURO dans `dist/musiques/`, puis lancer `tools/build_musiques.py` : il les met dans `kubejs/assets/mugsmp/`. Dépôt privé obligatoire avant de les pousser (droits réservés).
- **Échange entre joueurs** : Secure Trade, `/trade pseudo`, objets et expérience, à toute distance.
- **Marché public** : Numismatics Treasury. L'hôtel des ventes est commun à tout le serveur (vente directe ou enchère, 5 % de commission par défaut). Le « Shop joueur » vend un objet. Le « Shop serveur » n'a pas de recette : les administrateurs le posent au spawn, il achète ou vend sans limite. `/pay pseudo montant` envoie de l'argent. L'hôtel et le shop joueur demandent du laiton, donc le palier 2 : poser un hôtel des ventes au spawn dès l'ouverture.

- **Prix qui bougent** (`ventes.js`) : quand le serveur a vendu pour 20 000 dinars d'un même objet, son prix est divisé par deux. Il ne descend jamais sous 2 %. Chaque nuit, la moitié des ventes est oubliée.
- **Plat du jour** : un plat parmi 15, racheté trois fois son prix jusqu'à minuit.
- **Primes** (`primes.js`) : `/prime pseudo montant`, à partir de 100 dinars, sur un joueur connecté. Celui qui le tue touche tout. `/prime` donne la liste.
- **Grands travaux** (`travaux.js`) : `/travaux` et `/travaux donner montant`. Quatre chantiers de 30 000 à 75 000 dinars ; chacun donne trois jours de bonus au serveur, puis le suivant ouvre. Chaque tour complet coûte 25 % de plus.
- **Classement** (`commun.js`) : `/riches`, les cinq plus grosses fortunes. Compte les poches et la banque, pas les coffres.
- **Boss du samedi** (`samedi.js`) : le samedi à 21 h, heure d'Alger, un géant pendant 30 minutes. Six géants à tour de rôle, chacun avec un pouvoir toutes les vingt secondes. Le nom du prochain est annoncé dès le vendredi. 1 000 dinars fois le palier pour chaque joueur ayant fait au moins 2 % des dégâts, une fois et demie pour le meilleur. Il ne compte pas pour les paliers. **À faire avant l'ouverture : se placer au centre de l'arène et lancer `/samedi arene`**, sinon il n'apparaît jamais. `/samedi lancer` pour l'essayer.
- **Duels** (`duels.js`) : `/duel pseudo montant` (ou sans montant), à moins de 32 blocs. L'autre a 60 secondes pour `/duel accepter` ou `/duel refuser`. Les deux mises sont prises, puis 5 secondes de décompte sans dégâts. Le coup fatal ne tue pas : le gagnant prend tout, et les deux retrouvent leur vie. Fuir à plus de 80 blocs ou dépasser 5 minutes fait match nul. Se déconnecter, `/duel abandonner` ou mourir autrement fait perdre. Seul le coup de l'adversaire est arrêté : une créature, un autre joueur ou le vide tuent pour de vrai. Les primes ne comptent pas, et les mises sont rendues après un arrêt ou une panne.
- **Guilde** (`guilde.js`, écran dans notre mod : `EcranGuilde.java`) : un mur d'affiches et une réceptionniste au spawn. Un clic droit sur le devant du mur (`MurGuilde.java`) ou sur la réceptionniste ouvre l'écran : 24 affiches rangées par palier, avec le boss en 3D, le lieu, un conseil et la prime ; celles des paliers fermés sont scellées et ne disent pas quel boss. Une seule mission à la fois. `/guilde` rappelle la mission et ce qui reste à valider.
  - Installation (administrateur) : `/guilde placer` puis clic droit sur un bloc ou un personnage ; `/guilde mur` puis clic droit sur deux coins opposés (400 blocs au plus) ; `/guilde retirer` puis clic droit sur ce qu'il faut enlever. Casser un bloc du mur le retire aussi. Les murs voisins (16 blocs) se partagent les feuilles, et ceux du même plan fusionnent ; les feuilles vont sur la face cliquée. Un nouveau mur prend ses blocs aux anciens.
  - Réceptionniste : poser un personnage Easy NPC, choisir son skin, puis `/guilde placer` et clic droit dessus. Elle devient invulnérable. En créatif et accroupi, le clic garde son effet normal, pour la régler ou remplir un tableau d'affichage.
  - Primes : 300, 600, 900 et 1 200 dinars selon le palier, une fois et demie pour un boss qui ouvre un palier, et encore une fois et demie si l'affiche a été prise avant le combat. Payées une fois par joueur, à l'accueil, à tous ceux qui étaient à moins de 100 blocs.
  - La durée de chaque combat est notée dans `logs/kubejs/server.log` (chercher « MugSMP combat »), pour régler la vie des boss.
- **Chasse aux géants** (`geants.js`) : `/geants`, au palier 4. Sept boss : Maledictus, Scylla, Ender Guardian, Obsidilith, Annihilation Pursuer, Sun Spirit et Lunar Monstrosity. À la première victoire, 2 000 dinars pour chaque joueur à moins de 100 blocs, puis 8 000 de plus à tous les chasseurs quand les sept sont tombés. Un géant battu avant le palier 4 compte. Les quatre premiers ont maintenant plus de vie en groupe, comme les autres boss.
- **Soirée d'ouverture** (`ouverture.js`) : `/ouverture` (administrateur) bloque le jour 45 minutes, puis le soleil repart tout seul, même après un redémarrage. `/ouverture stop` l'arrête avant.
- **Journal** (`journal.js`) : publié le lundi, montré une fois à chaque joueur, puis `/journal`.
- **Messages de mort** (`morts.js`) : phrases à compléter par vous. Le message d'origine du jeu est coupé.
- **Paiements** : l'argent est pris dans les poches, puis à la banque.
- **Concours de build** : prévu pour la fin de la saison, pas encore écrit.

## Prix du shop (proposition du 22 décembre 2026, à valider)

Repère : 1 dinar en jeu = 1 dinar algérien. SNMG 2026 : 24 000 DA par mois, soit environ 1 100 DA par jour travaillé. Le cours n'est pas suivi en direct : les prix se règlent à la main dans chaque « Shop serveur ».

| Objet | Le joueur vend | Le joueur achète |
|---|---|---|
| Pierre taillée | 2 | — |
| Verre | 4 | — |
| Pomme de terre | 8 | 25 |
| Pain | 10 | 15 |
| Œuf | 12 | 22 |
| Charbon | 15 | — |
| Alliage d'andésite | 40 | — |
| Lingot de zinc | 60 | — |
| Lingot de fer | 70 | 140 |
| Roulé sucré | 80 | — |
| Lingot de laiton | 110 | — |
| Salade composée | 120 | — |
| Lingot d'acier | 140 | — |
| Soupe de légumes | 150 | — |
| Hamburger | 200 | — |
| Ragoût de bœuf | 250 | — |
| Poulet cru | 250 | 600 |
| Mouton cru | 300 | 750 |
| Lingot d'or | 400 | 2400 |
| Diamant | 800 | — |
| Mécanisme de précision | 900 | — |
| 64 poudres de béton | — | 1 300 |
| Seau de diesel | — | 310 |
| Seau d'essence | — | 470 |

- **Vendre** (`ventes.js`) : à moins de 200 blocs du spawn, `/vendre` montre les prix et `/vendre main` vend la pile tenue. Aucun plafond (décision du 22 décembre 2026) : ce sont les prix qui bougent qui freinent les fermes automatiques. Les prix ci-dessus sont ceux de départ.
- **Acheter** : ces prix se règlent à la main dans chaque « Shop serveur » au spawn. Toujours vendre plus cher que le prix de `/vendre`.
- L'or est compté à un dixième de gramme de 18 carats par lingot (24 200 DA le gramme en bijouterie), sinon un seul lingot vaudrait un mois de salaire.

## Avant l'ouverture du serveur

1. Repartir d'un monde neuf, avec le dossier `config` de la dernière archive.
2. Générer d'avance la zone du `/rtp`, sinon chaque `/rtp` fait ralentir le serveur : `chunky center 0 0`, `chunky radius 5000`, puis `chunky start`. Compter plusieurs heures et plusieurs Go de disque, à lancer sans joueurs.
3. Essai à plusieurs : ouverture d'un palier avec `/palier forcer`, combat de boss en groupe, `/rtp`, PvP, casse chez une autre équipe, radar de la minicarte.
4. Mesurer la mémoire sur un PC de 8 Go connecté au serveur.
5. Supprimer tous les fichiers `mugsmp-*.json` dans `kubejs/config/` (puis replacer l'arène avec `/samedi arene`) après les essais, pour repartir au palier 1 avec toutes les armes uniques.

## Serveur hors ligne et équipes

Le serveur est en mode hors ligne, car tous les joueurs n'ont pas de compte payant. FTB Teams ne reconnaissait pas ceux qui en ont un. `mods/mugsmp-correctif-1.2.8.jar` corrige ça (et agrandit le titre du menu) ; sa source est dans `tools/correctif-equipes/`. Ne pas passer le serveur en mode en ligne en cours de saison : les identifiants des joueurs changeraient et leur progression serait perdue.
