# MugSMP Saison 3 — conception du pack

Document de travail. Il fixe ce qu'on a décidé et ce qui reste à trancher. Les propositions non validées sont marquées **(proposition)**.

## Objectifs

- 10 à 12 joueurs actifs, débutants et expérimentés mélangés.
- Chacun choisit sa façon de jouer : aucune voie n'est obligatoire.
- Environ 4 mois avant le stade des méga projets : lent, mais jamais frustrant.
- Pas de verrou par niveau d'expérience. Les niveaux (Pufferfish's Skills) ne donnent que des bonus.
- Un arbre de quêtes (FTB Quests) guide tout le monde, une branche par voie.

## Base technique

- Minecraft 1.21.1, NeoForge, pack géré avec packwiz.
- Serveur : prévoir 12 à 16 Go de RAM pour ~380 mods et 12 joueurs, et 8 Go par joueur.

## Les voies

| Voie | Mods principaux |
|---|---|
| Classique | Better Combat, Simply Swords, Artifacts, Apotheosis, une quarantaine de boss (Cataclysm, Mowzie's Mobs, Bosses of Mass Destruction, Legendary Monsters, Bosses'Rise…), structures YUNG's, When Dungeons Arise, IDAS |
| Classes | RPG Series, classes officielles : Wizards, Paladins & Priests, Archers, Rogues & Warriors, avec Arsenal, Armory et Skill Tree |
| Tech | Create et une quarantaine d'addons (The Factory Must Grow, Diesel Generators, New Age, Aeronautics, Big Cannons, Nuclear, Stuff 'N Additions) |
| Magie | Iron's Spells 'n Spellbooks, Occultism, Malum, Nature's Aura, Psi |
| Forgeron | Silent Gear, Silent's Gems, Modular Golems |
| Artisan | Farmer's Delight et ses addons, Let's Do Vinery et Meadow, Brewin' And Chewin', Tide, Farming for Blockheads, Supplementaries, Chipped, Macaw's, Create: Numismatics pour le commerce |
| Exploration | Neuf dimensions : Twilight Forest, Aether, BetterEnd, BetterNether, Undergarden, Deeper and Darker, Eternal Starlight, Bumblezone, poches de Dimensional Doors |

Mods secrets : Mahou Tsukai, Dimensional Doors, Goety. Le détail des ajouts et des refus est dans [AJOUTS.md](AJOUTS.md).

Les systèmes d'équipement se chevauchent volontairement (Apotheosis, Silent Gear, Simply Swords, Stuff 'N Additions) : c'est la liberté de choix entre voies. La seule règle est qu'à palier égal, aucune voie ne doit être nettement plus forte que les autres.

La voie artisan n'a pas de palier de puissance. Elle vit du commerce (Wallet) : plats, boissons et blocs de déco se vendent aux autres voies.

## Les paliers

Chaque voie a quatre paliers. Pour passer au suivant, il faut une clé qui vient du monde. Tout le monde avance donc au même rythme, quelle que soit la voie.

| Palier | Période visée | Clé **(proposition)** | Ce qui s'ouvre |
|---|---|---|---|
| 1 | Semaines 1-3 | Aucune | Fer, Create mécanique, premiers sorts, cuisine de base |
| 2 | Semaines 4-7 | Un boss de surface au choix : Ferrous Wroughtnaut, Frostmaw (Mowzie's Mobs) ou un boss d'Illager Invasion | Diamant, vapeur et trains, forge de sorts, Silent Gear avancé |
| 3 | Semaines 8-12 | Un boss du Nether de Cataclysm : Ignis ou Netherite Monstrosity | Netherite, électricité et diesel, sorts rares |
| 4 | Semaines 13-16 | Ouverture collective de l'End (End Remastered), puis le dragon | Aether, Aeronautics, forage infini, sorts légendaires, Stuff 'N Additions |

Laisser le choix entre plusieurs boss par palier évite qu'un seul combat bloque tout le monde.

## Règles spéciales

Les freins au rush, l'accès aux mods secrets et les règles de serveur sont dans [REGLES.md](REGLES.md). Ils seront appliqués une fois le contenu du pack arrêté.

## Reste à décider

1. Valider ou changer les clés de chaque palier.
2. Statut de Occultism, Malum, Psi et The Undergarden (secret ou ouvert).
3. Règles de serveur : mort (GraveStone est installé), PvP, taille des claims.
4. Bordure du monde progressive : oui ou non.
6. Remplaçants manquants : style du chat, journal anti-grief, s'asseoir, From The Fog (datapack serveur).

## Reste à faire

1. Premier lancement de test : jamais fait. C'est lui qui génère les fichiers de config. Y mesurer la mémoire, et essayer le chargement à la demande de ModernFix (à vérifier avec Connected Glass et Chipped).
2. Unifier les matériaux en double (Almost Unified).
3. Configs des règles spéciales : Waystones, `/home` et `/tpa`, Dimensional Doors, Apotheosis, End Remastered, Sparse Structures.
4. Verrouillage des recettes par palier (KubeJS) et masquage des mods secrets.
5. Butin des structures par palier (LootJS) et taux d'apparition des créatures (In Control!).
6. Livre de quêtes (FTB Quests), conçu ici : une branche par voie, en français.
7. Arbres de compétences (Pufferfish's Skills, Skill Tree de la RPG Series).
8. Interface : placement des éléments à l'écran, carte de FTB Chunks désactivée au profit de Xaero, touches par défaut (Default Options).
9. Textes en français : astuces de Tips, kit de départ, messages du serveur.
10. Monde pré-généré avec Chunky, puis un week-end d'essai à quelques joueurs.

Pas de menu principal personnalisé.

## Idées de saison (sans mod)

- Hall de départ : tableau des quêtes, rue marchande (Numismatics), musée des trophées de boss, PNJ à indices.
- Une cérémonie à chaque palier : la clé se combat ensemble un soir annoncé.
- Concours à récompenses cosmétiques (titres, chapeaux, peluches) : pêche, cuisine, photo, construction.
- Chantier commun : un réseau de trains reliant toutes les bases.
- La piste des mods secrets conçue comme un jeu de piste.
- Fin de saison : visite des méga projets, puis monde mis en téléchargement.
