# MugSMP Saison 3 — suivi des ajouts

Toute la liste ci-dessous a été appliquée au pack le 20 décembre 2026, sauf ce qui figure dans « Reste à ajouter ». Twilight Forest et Cosmetic Armor Reworked viennent de CurseForge. Le pack n'a pas encore été lancé en jeu.

## Reste à ajouter

## Retirés

- Wallet (et son pack de ressources) : remplacé par Create: Numismatics.
- Open Parties and Claims : remplacé par FTB Chunks (une seule notion d'équipe).
- Veinminer (et sa bibliothèque Kotlin) : remplacé par FTB Ultimine.
- Metal Bundles : doublon avec Sophisticated Backpacks.
- Variants&Ventures : doublon avec Rotten Creatures.
- Villages&Pillages : doublon avec Towns and Towers.
- Iron's Gems 'n Jewelry : doublon avec Jewelry (RPG Series) et Silent's Gems.
- Let's Do Brewery : doublon avec Brewin' And Chewin'.

- Immersive Aircraft : le vol est réservé aux derniers paliers.
- The Lost Cities, Dimensional Dungeons, Knight Quest.
- Serene Seasons : l'hiver bloquait les cultures plusieurs jours réels.
- Create: Winery : doublon avec Let's Do Vinery.
- Let's Do Farm & Charm et Bakery : second système de cuisine, doublon avec Farmer's Delight. Vinery et Meadow restent.
- Building Wands : doublon avec Effortless Building.
- Every Compat et Woodworks : trop coûteux en mémoire (chaque meuble décliné dans chaque bois).
- Create: Power Loader : chargement permanent de zones, remplacé par celui de FTB Chunks, limité par équipe.
- Meubles les moins aboutis : Let's Do Furniture, Valhelsia Furniture, Cluttered.
- RPG Series « Plus » (non officiels) : Forcemaster, Berserker, Witcher, Bard, Elemental Wizards, Archers Expansion, Additional Jewelry, More Relics, More RPG Classes Skill Tree.

- Après le premier test (20 décembre 2026) :
  - IDAS (Integrated Dungeons and Structures) : exige Quark, qu'on a refusé.
  - Create: Bits 'n' Bobs : incompatible avec la version actuelle de The Factory Must Grow.
  - SilentGearJEI : exige un afficheur de butin qui révélerait les mods secrets.
  - WorldEdit : à la création d'un monde, il recalcule tous les états de tous les blocs. Avec Diagonal Walls (1024 états par mur), il bloquait le jeu plusieurs minutes et saturait la mémoire à 5 Go.

- Inventory Profiles Next et libIPN : retirés le 21 décembre 2026. Boutons et marqueurs de trop dans l'inventaire ; le tri reste assuré par Sophisticated Inventory Interactions.

- Après les mesures mémoire du 21 décembre 2026 (4,5 Go de données vivantes en solo pour 5 Go alloués) :
  - Diagonal Fences, Diagonal Walls, Diagonal Windows : environ 1,1 million d'états de blocs sur 2,48 millions.
  - Forgematica et MaFgLib : empêchaient ModernFix de charger le correcteur de données à la demande (environ 200 Mo).

## Remplacements ajoutés

- FTB Chunks, FTB Ultimine (dépôt FTB).

## Ajoutés

**Fin de saison**
- Draconic Evolution, avec Brandon's Core, CodeChicken Lib et Draconic Evolution Render Patcher (joueur : corrige l'affichage avec Sodium), ajouté le 27 décembre 2026. Seul mod surpuissant du pack. Fermé jusqu'à `/palier draconic ouvrir`, possible au palier 4.
- Tinkers Construct (Unofficial port), ajouté le 27 décembre 2026. Son identifiant est `modernfoundry`. Le Correctif 1.2.21 répare le contenu perdu des tables cassées, les objets perdus dans les poches d'outils, le plantage des flèches et les clics sur les machines de Create avec un plastron. Retirer ces corrections si une nouvelle version du port les contient.
- Quatre addons Tinkers de la 1.20.1 portés par nous, ajoutés le 27 décembre 2026 : Tinkers' Levelling Addon (niveau 5 au plus, 50 à l'origine), Tinkers' Weaponry (vitesses d'attaque baissées, « Bashing » réécrit), Engineer's Materials (améliorations Create seulement, sans ses matériaux déjà présents dans le port) et Tinkers' Planner (joueur). Sources dans `tools/ports-tinkers/`, compilation avec `python tools/build_ports_tinkers.py`.
- 35 matériaux Tinkers tirés des mods du pack, générés par `python tools/tinkers_materiaux.py` et verrouillés par palier.
- Apotheosis coupé sur tout l'équipement Tinkers (tag `modernfoundry:modifiable`, addons compris) par `kubejs/data/apotheosis/data_maps/item/loot_category_overrides.json`. Supprimer ce fichier le réactive, avec les affixes et gemmes déjà posés.
- Données réparées du port de Tinkers 1.6.1, dans `kubejs/data/` : `neoforge/loot_modifiers/`, les tags `minecraft/tags/{block,item,damage_type,entity_type}/`, `twilightforest/tags/` et `create/tags/`, et `modernfoundry/{loot_table,advancement}/`. Le port avait oublié ces fichiers ou les avait laissés au format 1.20.1. À retirer quand une version du port les contient.
- Swing Through Grass, ajouté le 27 décembre 2026. Seul le serveur en a besoin. Complète Better Combat, qui ne traverse l'herbe qu'avec les armes qu'il reconnaît.

**Monde**
- BetterEnd: New Dawn, BetterNether: New Dawn (portages non officiels), Bygone Nether
- Regions Unexplored
- Aquamirae, Tidal Towns, Moog's Voyager Structures, Towns and Towers
- Nature's Compass, Explorer's Compass
- Tous les YUNG's manquants, dont YUNG's Cave Biomes

**Dimensions**
- Twilight Forest (CurseForge), The Bumblezone, Eternal Starlight
- Addons Aether : Deep Aether, Aether Villages, Treasure Reforging, Explore Ruins: The Aether

**Créatures**
- Variantes : Creeper Overhaul, Enderman Overhaul, Rotten Creatures
- Faune : Spawn, Ecologics, Species, Ribbits
- Océan : Hybrid Aquatic
- Mobs of Mythology
- Pillards : It Takes a Pillage Continuation, Raided, When Dungeons Arise: Seven Seas
- Modular Golems
- Enhanced Celestials
- Utilitaires : TslatEntityStatus, Goety Cataclysm

**Boss**
- Bosses of Mass Destruction (portage NeoForge), The Graveyard, Ender Dragon Fight Remastered
- Déjà comptés ailleurs : Legendary Monsters, Bosses'Rise, Aquamirae, Twilight Forest

**RPG Series (le maximum)**
- Classes officielles : Wizards, Paladins & Priests, Archers, Rogues & Warriors
- Équipement : Arsenal, Armory, Jewelry, Relics
- Monde : Village Taverns, Gazebos
- Compétences : Skill Tree

**Armes légendaires**
- Arsenal (RPG Series), Legendary Monsters, Bosses'Rise, YDM's Weapon Master

**Stockage**
- Toute la famille Sophisticated : Storage in Motion, Inventory Interactions, Item Actions, Sorter, JEI Index, Storage Create Integration

**Artisan**
- Cuisine : Cooking for Blockheads, Ocean's Delight, End's Delight, My Nether's Delight, Miner's Delight, Corn Delight
- Pêche : Fish of Thieves (avec Tide, déjà présent)
- Déco : Effortless Building
- Art : Joy of Painting, Immersive Paintings, Chalk
- Ambiance : Immersive Melodies, Simple Hats, Doggy Talents Next, Pet Cemetery

**Magie**
- Nature's Aura
- Botania Revived, portage non officiel de Botania 1.21.1, ajouté le 27 décembre 2026. `config/botania-common.toml` remet les valeurs du mod officiel et coupe trois modules ajoutés par le portage : objets créatifs fabricables, asgardandelion (un million de mana par tick) et stockage Sophisticated (une case multipliée par un million). Ce fichier doit être le même sur le serveur et chez les joueurs. Le plafond de dégâts du gardien de Gaïa (32 dans l'officiel) reste levé, comme pour les autres boss.
- Le Correctif 1.2.23 répare sept défauts du portage : conteneur à ficelle rouge (objets doublés ou perdus), plantage de Corporea, sacoches, capes, pixies, hache en élémentium et enderlame. `kubejs/data/botania/` remet la tête de Gaïa et protège le contenu des boîtes contre les explosions.
- Hostile Neural Networks, ajouté le 27 décembre 2026. Paliers dans `paliers.js` : chambre de simulation au 2, fabricateur au 3, centre de données au 4, matières de l'End au 3. `kubejs/data/hostilenetworks/data_models/` retire le modèle du Mimic (il rouvrait la ferme à artefacts), l'œuf de dragon du modèle de l'Ender Dragon, et fait passer la simulation du Wither de 2560 à 8192 FE par tick.
- Ajoutés le même jour : MmmMmmMmmMmm (mannequin), Colorwheel (machines de Create avec shaders, joueurs seulement), KeyBind Bundles (joueurs seulement), Repeatable Trial Vaults, Observable (mesure ce qui ralentit le serveur : `/observable run`), AllTheLeaks et FastFurnace. FastFurnace, Repeatable Trial Vaults et Observable n'existent qu'en version bêta pour 1.21.1.
- Le Correctif 1.2.24 garde la forge de BetterNether deux fois plus rapide : avec FastFurnace, elle cuisait à la vitesse d'un four normal tout en usant son combustible deux fois plus vite.
- Fermés : les Mimics dans les générateurs (`kubejs/data/apothic_spawners/`), la table de décraft en entier (`disableUncrafting` et `disableUncraftingTable` dans `config/twilightforest-common.toml`) et l'armure Excelsius (`correctifs_recettes.js`). La quête de la table est retirée ; son texte reste à la fin de `quetes/textes/twilight.txt`.
- Alex's Mobs Continued et Alex's Caves Continued, portages non officiels, ajoutés le 27 décembre 2026 à la demande des joueurs, avec leur bibliothèque CodxLib.
  - Paliers (`paliers.js`) : carrière magnétique au 2 ; raygun, lance d'extinction, dreadbow, catalyseur funeste et fourneau nucléaire au 3 ; cape des ténèbres, bombe nucléaire, œuf de Tremorzilla et table de transmutation au 4. Le subterranodon et l'endergrade se montent au palier 4, comme tout ce qui vole. Mille-pattes, murmure, rafalleur et skreecher apparaissent à partir du palier 2.
  - `config/amc.json` : ver du vide à 400 points de vie, imicrème qui ne répare plus les objets (elle les doublait), transmutation limitée au butin des créatures et des coffres, et le champimeuh accepté pour créer le Mosco biscornu.
  - `config/alexscaves_biome_generation/` : réglages d'apparition des six grottes. Avec les réglages d'origine, elles n'apparaissaient pas dans notre terrain. Elles ne sont que dans les zones pas encore explorées.
  - Le Correctif 1.2.25 fait apparaître les grottes malgré Lithostitched, garde la progression du carnet des grottes après une mort, et rend le sous-mineur sensible aux potions lancées (sa pioche était impossible à obtenir).
  - `config/alexscaves-general.toml` : l'avertissement de génération (Twigs) est coupé, nos grottes apparaissent bien.
  - Alex's Caves n'a pas de traduction française : ses objets ont leur nom anglais en jeu.
  - `kubejs/data/alexscaves/worldgen/placed_feature/primordial_caves_lake.json` : les lacs des grottes primordiales ne partent plus du dernier bloc d'un chunk (0 à 14 au lieu de 0 à 15). Avec Aquamirae, un lac collé au bord lisait un chunk pas encore prêt et faisait planter le serveur (28 décembre 2026).
- Écartés : Masterful Botany (marteau qui casse les blocs des terrains protégés, runes supprimées, dépend d'une bibliothèque en version alpha), Create: Botanic Filters (sa licence interdit de le redistribuer dans le dépôt), Extra Botany Revived (trop puissant), AIOT Botania (compilé pour le Botania officiel).

**Agriculture et élevage**
- Cultures : Fruits Delight, Cultural Delights, Rustic Delight
- Outils de ferme : Farming for Blockheads, Animal Feeding Trough, Just Enough Breeding, Horse Expert, Crate Delight, Storage Delight

**Outils de serveur**
- Simple Backups, Packet Fixer, Crash Assistant
- LuckPerms (serveur seulement) : les droits sur les commandes. FTB Ranks reste pour les titres de chat et les délais de `/spawn` et `/rtp`
- Ping Wheel, FTB Ranks (dépôt FTB), Emojiful, Easy NPC, Starter Kit, No Chat Reports
- Confort : Leaves Be Gone, TrashSlot, Get It Together, Drops!
- GriefLogger

**Liant**
- Sparse Structures, Tips, Better Advancements

**Create, compléments**
- Bells & Whistles, Interiors, Design n' Decor, Framed, Bits 'n' Bobs, Vibrant Vaults, Copper & Zinc
- CreateBetterFps, Separate Sable Render Distance
- Create Nuclear (palier 4), Big Cannons: Advanced Technologies

**Déco, compléments**
- Macaw's : Fences and Walls, Stairs, Paths and Pavings, Trapdoors, Lights and Lamps, Paintings, Holidays
- Twigs
- Etched
- WaterFrames 3 (alpha) avec WaterMedia : télés, cadres et projecteurs qui lisent images et vidéos par lien. WaterMedia Binaries (152 Mo) n'est utile que chez les joueurs. Les trois se mettent à jour ensemble. Cache vidéo limité à 2 Go par joueur.

**Vanité**
- Cosmetic Armor Reworked (CurseForge) : emplacements d'armure cosmétiques, apparence sans statistiques
- Tenues : Immersive Armors, Fantasy Armor, More Armor Trims, Trimmable Tools
- Icarus, Elytra Trims
- Emotecraft, Armor Statues
- Titres de chat en récompense de quête (FTB Ranks), chapeaux Simple Hats en butin rare

**Finition et réglage**
- Almost Unified (un seul objet par matériau), Default Options (touches et réglages par défaut)
- In Control! (apparitions), Item Obliterator (retirer un objet du jeu), LootJS (butin, avec KubeJS)

**Dernière série**
- Groupe : Simple Radio, Let's Do Beachparty, Plushie Buddies, Luki's Crazy Chambers
- Bâtisseurs : TorchMaster (à rendre cher)
- Confort : Crafting Tweaks, Durability Tooltip, Spyglass Improvements, XP Tome
- Serveur : FastSuite, FastWorkbench, Alternate Current
- CC: Tweaked (ordinateurs programmables, en bêta)

**Commerce**
- Create: Numismatics

**Fluidité**
- Noisium, BadOptimizations, Ksyxis

- Connectivity et Cupboard (CurseForge), ajoutés le 21 décembre 2026 : le serveur coupait le client au bout de 30 s alors que JEI fige le jeu 40 s à la connexion.
- authmug : portage NeoForge du mod d'authentification personnel du serveur, ajouté le 21 décembre 2026. Il n'est pas sur Modrinth : son jar est livré directement dans `mods/`, seule exception à la règle « pas de jar dans le dépôt ».
- Simple Discord Rich Presence, ajouté le 23 décembre 2026 : Discord affiche « MugSMP S3 », le palier et la dimension (voir `tools/discord/LISEZMOI.md`).
- 14 tableaux de l'équipe, phrases du menu et réglages par défaut (`config/defaultoptions/options.txt`), ajoutés par Sadmug le 23 décembre 2026.
- NCL Skins, ajouté le 23 décembre 2026, galerie de skins en jeu (version bêta 1.4.0, celle du serveur). MugCL Skin + envoie le skin choisi aux autres joueurs.
- Customizable Player Models, Pehkui (taille des modèles) et Minecraft SQLite JDBC (pour NCL Skins), d'abord mis à la main sur le serveur, gardés et ajoutés au pack le 23 décembre 2026.
- Pack de textures Arid's Dimensional Resprites, ajouté le 23 décembre 2026 et activé par défaut.
- Charms (CurseForge) et le pack de textures Silent Updated, ajoutés le 25 décembre 2026.
- Alpha Below (joueur et serveur : le vieux Minecraft caché sous la bedrock), Forgiving Void (joueur et serveur : tomber dans le vide ramène en haut) et Particle Core (joueur : les particules hors de la vue ne sont plus dessinées), ajoutés le 26 décembre 2026.
- Pack de textures Mahou Resprite, ajouté le 26 décembre 2026 et activé par défaut.
- Colorful Hearts, ajouté le 25 décembre 2026, côté joueur : une seule rangée de cœurs colorés au lieu de plusieurs.
- Just Enough Effect Descriptions (joueur et serveur), Equipment Compare avec sa bibliothèque Iceberg, et Stylish Effects (côté joueur), ajoutés le 25 décembre 2026.
- Accessories et Accessories Compatibility Layer, ajoutés le 23 décembre 2026 : un seul menu d'accessoires pour tout le pack. Accessories était déjà là, caché dans l'Aether.
- Better Ping Display et Dynamic FPS, côté joueur : la latence en chiffres, et le jeu ralenti quand la fenêtre est en arrière-plan.
- Female Gender Mod, côté joueur et serveur : réglage de la silhouette du personnage.
- Enhanced Celestials 2 (Core, Default Lunar Events, et Shader Support côté joueur) remplace Enhanced Celestials.
- Accessible Step, ajouté le 23 décembre 2026, côté joueur : monte les blocs d'un cran sans sauter.
- MugCL Skin +, ajouté le 24 décembre 2026, remplace Skin Restorer. C'est un complément de NCL Skins, qu'il exige côté joueur : le skin et la cape choisis dans NCL Skins sont envoyés au serveur et visibles par tout le monde, même hors ligne. `/mclskin fetch <joueur>` recharge chez soi le skin d’un joueur connecté, `/mclskin refresh` redemande au serveur son propre skin de compte Minecraft (pour un autre joueur : opérateurs seulement). Il n'est pas sur Modrinth : son jar est livré dans `mods/`.

## Refusé

- Ars Nouveau et ses addons (trop puissant)
- Guard Villagers, The Hordes, Bountiful
- Aquaculture 2, Bountiful Fares, Veggies Delight, Create: Winery, Mythic Upgrades, Just Enough Resources
- Transmog, Wavey Capes, Not Enough Animations, Armourer's Workshop, Figura
- Easy Magic, Trade Cycling, Quality Food
- Cold Sweat, Tough As Nails, Hexerei, Theurgy
- Nether Depths Upgrade, Ad Astra
- Mods d'embellissement client (AmbientSounds, Sound Physics Remastered, Particle Rain, Battle Music, Enhanced Boss Bars)
- Advent of Ascension, DivineRPG, Born in Chaos, L2 Hostility, Improved Mobs
- Storage Drawers, Tom's Simple Storage (remplacés par Sophisticated)
- Mystical Agriculture, Productive Bees, Botany Pots, Butchery, Chef's Delight
- Quark, Applied Energistics 2, Refined Storage, Biomes O' Plenty

## Changements de statut

- Occultism et Malum : ouverts, extensions de la voie magie (plus secrets).
- Iris, Entity Model Features, Entity Texture Features, Connected Glass : conservés.
- Le Correctif 1.2.26 place les effets de potion des menus à côté des panneaux que les mods déclarent à JEI, au lieu de les coller au menu.
- Le Correctif 1.2.27 cache les boutons de tri de Sophisticated Inventory Interactions quand ceux de Sophisticated Sorter sont déjà là, ou quand ils couvriraient une case. Ses touches marchent toujours, et le clic molette suit l'ordre de tri choisi.
- Icône du bouton des accessoires (`kubejs/assets/accessories/`) : fichiers `button_small` repris tels quels de Curios API (LGPL-3.0-or-later).
- Le Correctif 1.2.28 place la barre des sorts d'Iron's Spells juste au-dessus de celle des classes, centrée dessus à toutes les tailles d'écran. Il limite aussi à une fois par coup les dégâts de zone propres aux armes de Tinkers et de Draconic Evolution, que Better Combat relançait à chaque cible.
- My HUD Not Yours (CurseForge, côté joueur), ajouté le 28 décembre 2026 : F9 ouvre l'éditeur, chacun place les éléments de son interface à la souris. Les positions restent dans `config/myhudnotyours/hud-layout.json`.
- Le Correctif 1.2.29 fait marcher cet éditeur avec les cœurs et les effets de potion, que Colorful Hearts, Tinkers et Stylish Effects dessinent à la place du jeu. Sans lui, les déplacer décalait aussi le reste de l'écran.
- Le Correctif 1.2.30 supprime le gel du serveur à chaque connexion (6 secondes mesurées avec spark le 28 décembre 2026). Environ 24 000 succès invisibles, qui ne servent qu'à débloquer une recette, ne sont plus chargés : Quark débloque déjà toutes les recettes, et son réglage `Filter Recipe Advancements` est sans effet dans cette version. Le fichier de succès de chaque joueur est aussi lu sans comparer toutes ses lignes entre elles.
- Better Combat : 76 armes de plus ont leurs mouvements (`kubejs/data/<mod>/weapon_attributes/`), surtout celles de Tinkers, Draconic Evolution et Cataclysm, et les hachettes de Garnished. Laissées à part car leur clic gauche a déjà un effet spécial : le fouet de tendon, le gourdin primitif, le pickarang et le boulet à chaîne.
