// MugSMP - journal du serveur.
//
// Les autres scripts y notent ce qui se passe. Chaque lundi, la semaine est
// publiée : les joueurs présents la voient tout de suite, les autres à leur
// prochaine connexion. /journal la réaffiche.

const MUGSMP_JOURNAL_ETAT = 'kubejs/config/mugsmp-journal.json'

function mugsmpJournalVide() {
  return { premieres: [], contrats: [], primes: [], travaux: [], samedi: [], geants: [], duels: [], betises: [], ventes: {}, morts: {} }
}

function mugsmpJournalLire() {
  let etat = mugsmpComLire(MUGSMP_JOURNAL_ETAT, { semaine: 0, numero: 0, courant: mugsmpJournalVide(), publie: [], lus: {} })
  let vide = mugsmpJournalVide()
  Object.keys(vide).forEach(rubrique => {
    if (etat.courant[rubrique] === undefined) etat.courant[rubrique] = vide[rubrique]
  })
  return etat
}

// Ajoute une phrase à une rubrique (les 30 dernières sont gardées).
function mugsmpJournalNoter(rubrique, phrase) {
  let etat = mugsmpJournalLire()
  etat.courant[rubrique].push(phrase)
  etat.courant[rubrique] = etat.courant[rubrique].slice(-30)
  mugsmpComEcrire(MUGSMP_JOURNAL_ETAT, etat)
}

// Ajoute à un total par joueur (ventes, morts).
function mugsmpJournalAjouter(rubrique, nom, nombre) {
  let etat = mugsmpJournalLire()
  etat.courant[rubrique][nom] = (etat.courant[rubrique][nom] || 0) + nombre
  mugsmpComEcrire(MUGSMP_JOURNAL_ETAT, etat)
}

function mugsmpJournalRediger(numero, courant) {
  let lignes = ['§6§lLe journal de MugSMP, numéro ' + numero]
  let premier = total => Object.keys(total).sort((a, b) => total[b] - total[a])[0]
  if (courant.premieres.length) lignes.push('§dPremières§r : ' + courant.premieres.slice(0, 6).join(', ') + (courant.premieres.length > 6 ? ' et ' + (courant.premieres.length - 6) + ' autres' : ''))
  if (courant.samedi.length) lignes.push('§4Samedi§r : ' + courant.samedi[courant.samedi.length - 1])
  if (courant.geants.length) lignes.push('§5Géants§r : ' + courant.geants.join(', '))
  lignes.push('§6Contrat§r : ' + (courant.contrats.length ? courant.contrats.join(', ') : 'pas rempli, on dort ou quoi'))
  if (courant.travaux.length) lignes.push('§bTravaux§r : ' + courant.travaux.join(', '))
  if (courant.primes.length) lignes.push('§cPrimes§r : ' + courant.primes.slice(-3).join(', '))
  if (courant.duels.length) lignes.push('§cDuels§r : ' + courant.duels.slice(-3).join(', '))
  let vendeur = premier(courant.ventes)
  if (vendeur) lignes.push('§eCommerçant de la semaine§r : ' + vendeur + ', ' + courant.ventes[vendeur] + ' dinars de ventes')
  let mort = premier(courant.morts)
  if (mort) lignes.push('§7Cimetière§r : ' + mort + ' est mort ' + courant.morts[mort] + ' fois')
  if (courant.betises.length) lignes.push('§7Mort la plus bête§r : ' + courant.betises[Math.floor(Math.random() * courant.betises.length)])
  return lignes
}

function mugsmpJournalMontrer(joueur, etat) {
  etat.publie.forEach(ligne => joueur.tell(ligne))
  etat.lus[String(joueur.username)] = etat.numero
}

ServerEvents.tick(event => {
  if (event.server.tickCount % 1200 !== 0) return
  let semaine = mugsmpComTemps().semaine
  let etat = mugsmpJournalLire()
  if (etat.semaine === semaine) return
  // Tout premier démarrage : rien à publier.
  if (etat.semaine > 0) {
    etat.numero++
    etat.publie = mugsmpJournalRediger(etat.numero, etat.courant)
    etat.courant = mugsmpJournalVide()
    event.server.players.forEach(joueur => mugsmpJournalMontrer(joueur, etat))
  }
  etat.semaine = semaine
  mugsmpComEcrire(MUGSMP_JOURNAL_ETAT, etat)
})

PlayerEvents.loggedIn(event => {
  let etat = mugsmpJournalLire()
  if (mugsmpComNouveau(event.player) || etat.numero === 0 || etat.lus[String(event.player.username)] === etat.numero) return
  mugsmpJournalMontrer(event.player, etat)
  mugsmpComEcrire(MUGSMP_JOURNAL_ETAT, etat)
})

ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(
    Commands.literal('journal').executes(contexte => {
      let etat = mugsmpJournalLire()
      let lignes = etat.numero > 0 ? etat.publie : ['Le premier numéro du journal sort lundi.']
      lignes.forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
      return 1
    })
  )
})
