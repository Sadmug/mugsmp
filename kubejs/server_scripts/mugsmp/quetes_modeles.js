// MugSMP - quêtes des modèles de données (Hostile Neural Networks).
//
// FTB Quests ne sait pas lire le niveau d'un modèle. Quand un modèle arrive ou
// change dans l'inventaire d'un joueur, ce script valide les tâches des niveaux
// atteints. Les numéros viennent de tools/build_quests.py, comme ceux des boss :
// tools/test_phase1.js vérifie qu'ils sont à jour.

// Données demandées par chaque niveau, et la tâche du livre qui va avec.
const MUGSMP_MODELES_NIVEAUX = [
  { donnees: 6, tache: '199DCC8406668C85' },
  { donnees: 54, tache: '02EF71160CD8C707' },
  { donnees: 354, tache: '7A7A71C776525AE8' },
  { donnees: 1254, tache: '58D4E340270A2B62' }
]

// Meilleur niveau déjà annoncé au livre, par joueur, pour ne pas répéter la commande.
const mugsmpModelesVus = {}
let mugsmpModelesOutil = null

function mugsmpModelesValider(serveur, nom, donnees) {
  let niveau = MUGSMP_MODELES_NIVEAUX.filter(n => donnees >= n.donnees).length
  for (let i = mugsmpModelesVus[nom] || 0; i < niveau; i++) {
    serveur.runCommandSilent('ftbquests change_progress ' + nom + ' complete ' + MUGSMP_MODELES_NIVEAUX[i].tache)
  }
  mugsmpModelesVus[nom] = Math.max(mugsmpModelesVus[nom] || 0, niveau)
}

PlayerEvents.inventoryChanged('hostilenetworks:data_model', event => {
  if (!mugsmpModelesOutil) mugsmpModelesOutil = Java.loadClass('dev.shadowsoffire.hostilenetworks.item.DataModelItem')
  if (event.player.isCreative() || event.player.isSpectator()) return
  mugsmpModelesValider(event.server, String(event.player.username), Number(mugsmpModelesOutil.getData(event.item)))
})
