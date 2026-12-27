// MugSMP - message de bienvenue, affiché une seule fois par joueur.
// Le texte se change ici, une ligne par message.
const MUGSMP_ACCUEIL = [
  '§6Bienvenue sur MugSMP saison 3 !',
  '§eJ§r ouvre le livre de quêtes : commence par le chapitre « Bienvenue », il explique tout.',
  '§eL§r ouvre ton §eTome akashique§r, avec tous les guides des mods : clique un livre pour le lire. Garde le tome dans ton inventaire. Perdu ? §e/tome§r en redonne un.',
  '§eO§r ouvre tes compétences. §eM§r (à droite du N) ouvre la carte. §eC§r fait une roulade.',
  'Passe la souris sur un objet et appuie sur §eR§r pour voir sa recette, §eU§r pour voir à quoi il sert.',
  'Commandes utiles : §e/palier§r, §e/sethome§r, §e/home§r, §e/tpa§r, §e/spawn§r, §e/rtp§r.',
  'Pour échanger avec un joueur : §e/trade pseudo§r. §e/contrat§r montre l’objectif de la semaine, §e/exploits§r les premières du serveur.',
  'Besoin d’argent ? Les quêtes en donnent, et au spawn §e/vendre§r rachète tes ressources et tes plats.',
  'La vie du serveur : §e/guilde§r, §e/travaux§r, §e/prime§r, §e/duel§r, §e/riches§r, §e/samedi§r et §e/journal§r.',
  'Si tu meurs, une tombe garde tes affaires et §e/back§r t’y ramène. Pas de stress.'
]

// Le jeu reste figé 35 à 45 secondes à l'arrivée (JEI) : on attend que le
// joueur bouge la souris, puis une ligne toutes les trois secondes.
PlayerEvents.loggedIn(event => {
  if (event.player.persistentData.getBoolean('mugsmpAccueil')) return
  let nom = String(event.player.username)
  let serveur = event.server
  let yaw = event.player.getYaw()
  let pitch = event.player.getPitch()
  let rang = -1
  serveur.scheduleRepeatingInTicks(60, tache => {
    let joueur = null
    serveur.players.forEach(present => { if (String(present.username) === nom) joueur = present })
    if (!joueur) {
      tache.clear()
      return
    }
    if (rang < 0 && joueur.getYaw() === yaw && joueur.getPitch() === pitch) return
    rang++
    joueur.tell(MUGSMP_ACCUEIL[rang])
    if (rang < MUGSMP_ACCUEIL.length - 1) return
    joueur.persistentData.putBoolean('mugsmpAccueil', true)
    tache.clear()
  })
})

// Le mod des familiers redonne son guide à la connexion, alors qu'il est déjà
// dans le tome. On retire seulement les exemplaires arrivés depuis la dernière
// déconnexion.
const MUGSMP_ACCUEIL_GUIDE = 'alshanex_familiars:familiar_guide'

function mugsmpAccueilGuides(joueur) {
  let sac = joueur.inventory
  let total = 0
  for (let i = 0; i < sac.getContainerSize(); i++) {
    let pile = sac.getItem(i)
    if (String(pile.id) === MUGSMP_ACCUEIL_GUIDE) total += pile.getCount()
  }
  return total
}

PlayerEvents.loggedOut(event => {
  event.player.persistentData.putInt('mugsmpGuides', mugsmpAccueilGuides(event.player))
})

PlayerEvents.loggedIn(event => {
  let joueur = event.player
  let serveur = event.server
  let avant = joueur.persistentData.getInt('mugsmpGuides')
  serveur.scheduleInTicks(20, () => {
    let surplus = mugsmpAccueilGuides(joueur) - avant
    if (surplus > 0) serveur.runCommandSilent('clear ' + joueur.username + ' ' + MUGSMP_ACCUEIL_GUIDE + ' ' + surplus)
  })
})
