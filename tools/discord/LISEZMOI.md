# Affichage Discord « MugSMP S3 »

À faire une seule fois, par un seul d'entre vous :

1. Va sur https://discord.com/developers/applications et clique sur **New Application**.
2. Nomme-la **MugSMP S3** : c'est ce nom que Discord affiche après « Joue à ».
3. Dans **Rich Presence → Art Assets**, ajoute les sept images `logo`, `loading`, `menu`, `palier_1`, `palier_2`, `palier_3` et `palier_4` de ce dossier, sans changer leur nom.
4. Dans **General Information**, copie l'**Application ID**.
5. Dans `config/sdrp-common.json5`, mets ce numéro dans `clientId` et passe `enabled` à `true`.

L'Application ID est public, il peut être partagé. Le « Client Secret » et le jeton de bot ne servent pas ici : ne les donne à personne.

Discord peut mettre quelques minutes à afficher de nouvelles images.
