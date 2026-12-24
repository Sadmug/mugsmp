# MugSMP Saison 3

## 24 décembre 2026 — Phase 1, correctif 1.2.2

Minecraft 1.21.1 · NeoForge 21.1.268 · pack 2.0.0

### Jeu et économie

- Le spawn reporte le reste de chaque arrondi sur la prochaine vente du même joueur. Au prix minimum, vendre 13 pierres taillées en boucle ne permet plus d'obtenir systématiquement un dinar par lot. Une offre trop petite pour être payée est refusée sans prendre la pile.
- Les paiements par les commandes du serveur refusent les montants négatifs, nuls, fractionnaires ou hors de la plage des entiers sûrs.
- Les restrictions des paliers utilisent une seule recherche KubeJS avec les mêmes filtres. Les recettes des yeux de l'End restent bloquées aux quatre paliers.
- La synchronisation de l'instance de test libère R pour JEI si Iris utilisait encore ce raccourci sans modificateur. Elle conserve les autres affectations, dont la roue des sorts en jeu.

### Connexion, recettes et livres

- Small Ships ne tente plus de migrer un fichier TOML pour une configuration NeoForge reçue en mémoire.
- Le correctif convertit les anciens formats de fluides et de résultats de sept familles de recettes Create avant lecture par KubeJS. Il conserve les quantités, les probabilités et les étapes d'assemblage.
- Garnished évite la double inscription des catégories JEI. The Undergarden transmet uniquement les conversions que sa catégorie sait afficher. Les recettes du jeu restent disponibles.
- Le guide Patchouli de Yuushya utilise une icône de livre pour les anciens outils absents du registre.
- Suppression des clés non reconnues dans JEI, Entity Model Features et ImmediatelyFast. La recherche dans les infobulles JEI reste activée.

### Ressources du client

- L'atlas redirige 31 textures vides de TFMG vers les ressources valides du mod, dont le GPL, le napalm et le plastique fondu.
- Les corrections de lecture GeckoLib ciblent les vecteurs invalides de l'escargot et les termes NaN de deux animations de Mowzie's Mobs. Valeurs de repli utilisées pour les coordonnées illisibles, 0 en position et rotation, 1 pour l'échelle.
- Le chargement ignore le doublon du paladin de Legendary Monsters dont le nom contient des caractères interdits. La texture valide est identique.
- Le pack Mugsmp_title remplace les anciens marqueurs invisibles du Gwibling et du Mimic par les réglages JSON de FTB Library. Les deux icônes restent désactivées par défaut.
- Conversion des cinq conseils Deep Aether au format Tips, correction d'une image hors limites pour la poussière de Garnished et ciblage de la planche réellement posée par la passerelle Copycats pour Sable.

### Installation et maintenance

- L'archive client est `MugSMP-S3-test.mrpack` à la racine. Le constructeur en place une copie dans `dist/`. Les 12 dépendances FTB et CurseForge intégrées à l'export précédent restent embarquées.
- Sur une installation manuelle, remplacer le précédent `mugsmp-correctif-*.jar` par la version 1.2.2. Ne garder qu'une seule version. L'archive serveur n'est pas déployée automatiquement.
- `python tools/build_correctif.py` compile le mod avec un JDK 21+ et les bibliothèques de l'instance Prism de test sous Windows. Après modification des fichiers du pack, actualiser l'index avec `packwiz refresh`.
- `python tools/build_client_pack.py` utilise une instance déjà équipée et le cache serveur. `python tools/build_server_pack.py --no-download` reconstruit le ZIP serveur hors ligne.
- `python tools/sync_test_instance.py --check` vérifie les empreintes sans modifier le jeu. Sans `--check`, le script refuse une archive périmée, prépare les fichiers puis sauvegarde les éléments remplacés dans `dist/backups/`. Les JAR hors pack et les anciens chapitres de quêtes sont archivés. Fermer Minecraft avant toute écriture.

### Contrôles et limites

- Contrôles hors jeu de la phase 1 sur les 2 511 quêtes, les quatre paliers, les paiements, les ventes fractionnées et les recettes des mods installés. Les contrôles de structure ne prouvent pas que chaque quête est réalisable en survie.
- La version intermédiaire 1.2.1 a atteint le menu. La version 1.2.2 reste à valider en jeu, notamment la connexion multijoueur, les recettes JEI, le tome, les animations, les distributeurs et les performances.
- Les erreurs des services de profil et de Realms en mode hors ligne, les contrôles de version distants de Xaero et Wover et le diagnostic de métadonnées Terralith restent distincts des corrections locales.
