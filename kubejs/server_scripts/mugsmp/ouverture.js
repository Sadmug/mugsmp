// MugSMP - soirée d'ouverture.
//
// /ouverture (administrateur) : le soleil reste levé 45 minutes, le temps que
// tout le monde s'installe. /ouverture stop y met fin plus tôt.
// L'heure de fin est gardée : un redémarrage ne laisse pas le jour bloqué.

const MUGSMP_OUVERTURE_ETAT = 'kubejs/config/mugsmp-ouverture.json'
const MUGSMP_OUVERTURE_DUREE = 45
const MUGSMP_OUVERTURE_RAPPEL = 10

function mugsmpOuvertureLire() {
  return mugsmpComLire(MUGSMP_OUVERTURE_ETAT, { actif: false, fin: 0, rappel: false })
}

function mugsmpOuvertureMinute() {
  return Math.floor(Date.now() / 60000)
}

function mugsmpOuvertureLancer(serveur) {
  mugsmpComEcrire(MUGSMP_OUVERTURE_ETAT, { actif: true, fin: mugsmpOuvertureMinute() + MUGSMP_OUVERTURE_DUREE, rappel: false })
  serveur.runCommandSilent('gamerule doDaylightCycle false')
  serveur.runCommandSilent('time set day')
  serveur.tell('§6[Ouverture]§r La saison 3 commence ! Il fait jour pendant ' + MUGSMP_OUVERTURE_DUREE + ' minutes.')
  serveur.tell('Restez à deux ou trois, un habitué par groupe. Trouvez un coin, posez vos lits, et suivez le chapitre « Bienvenue » (touche §eJ§r).')
}

function mugsmpOuvertureFinir(serveur, etat) {
  etat.actif = false
  mugsmpComEcrire(MUGSMP_OUVERTURE_ETAT, etat)
  serveur.runCommandSilent('gamerule doDaylightCycle true')
  serveur.tell('§6[Ouverture]§r Le soleil repart : la première nuit arrive. Rentrez chez vous.')
}

ServerEvents.tick(event => {
  if (event.server.tickCount % 200 !== 0) return
  let etat = mugsmpOuvertureLire()
  if (!etat.actif) return
  let reste = etat.fin - mugsmpOuvertureMinute()
  if (reste <= 0) {
    mugsmpOuvertureFinir(event.server, etat)
    return
  }
  if (reste > MUGSMP_OUVERTURE_RAPPEL || etat.rappel) return
  etat.rappel = true
  mugsmpComEcrire(MUGSMP_OUVERTURE_ETAT, etat)
  event.server.tell('§6[Ouverture]§r Encore ' + reste + ' minutes de jour garanti.')
})

ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(
    Commands.literal('ouverture')
      .requires(source => source.hasPermission(2))
      .executes(contexte => {
        mugsmpOuvertureLancer(contexte.source.server)
        return 1
      })
      .then(
        Commands.literal('stop').executes(contexte => {
          let etat = mugsmpOuvertureLire()
          if (!etat.actif) {
            contexte.source.sendSystemMessage(Text.of('Aucune ouverture en cours.'))
            return 0
          }
          mugsmpOuvertureFinir(contexte.source.server, etat)
          return 1
        })
      )
  )
})
