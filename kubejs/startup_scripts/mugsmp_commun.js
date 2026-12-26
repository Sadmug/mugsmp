// Compteurs d'écriture partagés par toutes les copies des scripts serveur (voir
// server_scripts/mugsmp/commun.js). Un script serveur ne peut rien ajouter à
// global : l'objet doit donc être créé ici, au démarrage du jeu.
global.mugsmpEcrits = {}
