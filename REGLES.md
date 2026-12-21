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
- **Événements de monde** (validé) : les lunes de sang d'Enhanced Celestials ne commencent qu'au palier 2.
- **Chargement permanent de zones** (validé) : uniquement par FTB Chunks, avec une petite limite par équipe (nombre à fixer).
- **Carry On** (validé) : laissé tel quel, sans restriction.
- **Minage en veine** (validé) : FTB Ultimine limité à 16 blocs.
- **Générateurs de monstres** (proposition) : déplacement des générateurs d'Apotheosis restreint.
- **Waystones** (validé) : seulement les pierres trouvées dans le monde, pas de fabrication, coût en expérience selon la distance. Les trains, avions et bateaux gardent leur intérêt.
- **Ressources infinies** : Create Ore Excavation et générateurs de pierre repoussés au palier 4.
- **Apotheosis** : butin puissant calé sur les paliers, pas disponible dès le début.
- **Bordure du monde (proposition)** : elle s'agrandit à chaque palier. Les joueurs restent proches au début, et chaque ouverture est un événement.

## Mods secrets

Aucune quête visible, objets masqués dans JEI, recettes d'entrée retirées. L'accès passe par un butin rare et des indices dispersés.

| Mod | Accès caché **(proposition)** |
|---|---|
| Mahou Tsukai | Objet de départ dans le coffre d'une structure difficile ; indice dans une quête de magie avancée |
| Dimensional Doors | Génération naturelle des failles désactivée ; une seule porte à trouver, puis fabrication débloquée |
| Goety | Ses créatures et structures restent visibles dans le monde, ce qui sert le mystère ; seule la façon d'y entrer est cachée, sans indice en quête |
| Occultism, Malum, Psi, The Undergarden | À décider : secrets ou voies ouvertes |

Trop de secrets ne sont plus des secrets : en garder trois vraiment cachés et ouvrir les autres est sans doute le bon équilibre.

## Règles de serveur

- **Téléportation** (validé) : `/tpa` autorisé. `/home` autorisé avec un seul point par joueur et un temps de recharge. Les autres commandes de téléportation de FTB Essentials (`/back`, `/rtp`, `/spawn` à décider) sont désactivées.
- **Mort** (validé) : une tombe GraveStone garde l'inventaire.
- **Create Nuclear** (validé) : verrouillé au palier 4.
- **Armes légendaires (proposition)** : jamais fabricables, seulement sur des boss ou en donjon.
- À décider : PvP, taille des claims (FTB Chunks), durée du temps de recharge de `/home`.

## Mémoire

- PC le plus modeste du groupe : 8 Go. Cible : le pack doit tourner avec 5 Go alloués au jeu.
- Chargement à la demande de ModernFix activé dans `config/modernfix-mixins.properties`. À vérifier au premier lancement avec Connected Glass et Chipped.
- Retirés pour la mémoire : Every Compat, Woodworks. Gardés malgré leur coût : Diagonal Fences/Walls/Windows, tous les Macaw's, Chipped, Rechiseled.
- Premier test à 5 Go (20 décembre 2026) : le jeu atteint le menu, mais la création d'un monde sature la mémoire. WorldEdit retiré pour cette raison. Si ça ne suffit pas, le suivant sur la liste est Diagonal Walls : il crée une copie à 1024 états de chaque mur de chaque mod.

## Appliqué dans les configs (21 décembre 2026, pas encore vérifié en jeu)

- **Téléportation** (`defaultconfigs/ftbessentials-server.snbt`) : `/home` limité à un point, recharge de 30 minutes, 5 secondes d'attente ; `/tpa` avec 60 secondes de recharge ; `/spawn` gardé avec 10 minutes de recharge ; `/back`, `/rtp` et `/playerspawn` désactivés. Les commandes d'établi, d'enclume, de coffre de l'Ender, de forge et de tailleur de pierre à distance sont désactivées aussi.
- **Waystones** (`kubejs/server_scripts/mugsmp/waystones.js`) : toutes les recettes du mod sont retirées. Le coût en expérience selon la distance est le réglage par défaut du mod (1 niveau par 100 blocs, 27 au plus).
- **Dimensional Doors** (`config/dimdoors-config.json5`) : failles et portails naturels interdits dans les neuf dimensions du pack. L'accès caché reste à faire.
- **Minicarte** (`config/xaero/minimap/default_radar_categories_server.json`) : les joueurs des autres équipes ne s'affichent plus sur le radar. À vérifier en multijoueur, y compris que les alliés FTB Teams restent visibles.
- **FTB Ultimine** (`config/ftbultimine-server.snbt`) : 16 blocs au plus par action, au lieu de 64.
- **Carte de FTB Chunks** : rien à faire, elle se désactive seule quand Xaero est présent.
