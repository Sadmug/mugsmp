// MugSMP - message de bienvenue, affiché une seule fois par joueur.
// Le texte se change ici, une ligne par message.
const MUGSMP_ACCUEIL = [
  '§6Bienvenue sur MugSMP saison 3 !',
  '§eJ§r ouvre le livre de quêtes : commence par le chapitre « Bienvenue », il explique tout.',
  'Le §eTome akashique§r de ton inventaire contient les guides des mods : clic droit pour en choisir un, clic gauche dans le vide pour le ranger.',
  '§eK§r ouvre tes compétences. §eM§r ouvre la carte.',
  'Passe la souris sur un objet et appuie sur §eR§r pour voir sa recette, §eU§r pour voir à quoi il sert.',
  'Commandes utiles : §e/palier§r, §e/sethome§r, §e/home§r, §e/tpa§r, §e/spawn§r, §e/rtp§r.',
  'Pour échanger avec un joueur : §e/trade pseudo§r. §e/contrat§r montre l’objectif de la semaine, §e/exploits§r les premières du serveur.',
  'Besoin d’argent ? Les quêtes en donnent, et au spawn §e/vendre§r rachète tes ressources et tes plats.',
  'La vie du serveur : §e/travaux§r, §e/prime§r, §e/riches§r, §e/samedi§r et §e/journal§r.',
  'Si tu meurs, une tombe garde tes affaires. Pas de stress.'
]

PlayerEvents.loggedIn(event => {
  let joueur = event.player
  if (joueur.persistentData.getBoolean('mugsmpAccueil')) return
  joueur.persistentData.putBoolean('mugsmpAccueil', true)
  MUGSMP_ACCUEIL.forEach(ligne => joueur.tell(ligne))
})
