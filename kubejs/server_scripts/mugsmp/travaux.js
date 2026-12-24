// MugSMP - grands travaux.
//
// Une cagnotte commune, un chantier à la fois. Quand elle est pleine, tout le
// serveur profite d'un bonus pendant trois jours, puis le chantier suivant
// commence. Chaque tour complet coûte 25 % de plus.

const MUGSMP_TRAVAUX_ETAT = 'kubejs/config/mugsmp-travaux.json'
const MUGSMP_TRAVAUX_DUREE = 3 * 24 * 60
const MUGSMP_TRAVAUX_HAUSSE = 0.25
// Un chantier coûte au moins cette part de tout l'argent du serveur (relevé de /riches).
const MUGSMP_TRAVAUX_FORTUNE = 0.15

const MUGSMP_TRAVAUX = [
  { nom: 'Refaire les routes', cout: 30000, effet: 'minecraft:speed', bonus: 'tout le monde court plus vite' },
  { nom: 'Ouvrir la mine communale', cout: 50000, effet: 'minecraft:haste', bonus: 'tout le monde mine plus vite' },
  { nom: 'Construire le grand marché', cout: 60000, vente: 1.25, bonus: 'le spawn achète 25 % plus cher' },
  { nom: 'Organiser le banquet', cout: 75000, effet: 'minecraft:health_boost', bonus: 'tout le monde a deux cœurs de plus' }
]

function mugsmpTravauxLire() {
  return mugsmpComLire(MUGSMP_TRAVAUX_ETAT, { numero: 0, verse: 0, dons: {}, actif: -1, fin: 0 })
}

function mugsmpTravauxCout(etat) {
  let chantier = MUGSMP_TRAVAUX[etat.numero % MUGSMP_TRAVAUX.length]
  let normal = Math.round(chantier.cout * (1 + MUGSMP_TRAVAUX_HAUSSE * Math.floor(etat.numero / MUGSMP_TRAVAUX.length)))
  return Math.min(4 * normal, Math.max(normal, etat.cout || 0))
}

function mugsmpTravauxMinute() {
  return Math.floor(Date.now() / 60000)
}

// Bonus en cours, ou null.
function mugsmpTravauxActif(etat) {
  return etat.actif >= 0 && mugsmpTravauxMinute() < etat.fin ? MUGSMP_TRAVAUX[etat.actif] : null
}

function mugsmpTravauxVente() {
  let actif = mugsmpTravauxActif(mugsmpTravauxLire())
  return actif && actif.vente ? actif.vente : 1
}

function mugsmpTravauxDonner(joueur, montant) {
  let etat = mugsmpTravauxLire()
  if (mugsmpTravauxActif(etat)) {
    joueur.tell('§b[Travaux]§r Un bonus est déjà en cours, le prochain chantier ouvre juste après.')
    return 0
  }
  let cout = mugsmpTravauxCout(etat)
  let don = Math.min(montant, cout - etat.verse)
  if (don <= 0) return 0
  if (!mugsmpComPayer(joueur, don)) {
    joueur.tell('§b[Travaux]§r Tu n\'as pas ' + don + ' dinars dans tes poches et à la banque.')
    return 0
  }
  let nom = String(joueur.username)
  let chantier = MUGSMP_TRAVAUX[etat.numero % MUGSMP_TRAVAUX.length]
  etat.verse += don
  etat.dons[nom] = (etat.dons[nom] || 0) + don
  joueur.server.tell('§b[Travaux]§r ' + nom + ' donne ' + don + ' dinars : ' + etat.verse + ' sur ' + cout + '.')
  if (etat.verse >= cout) {
    let meilleur = Object.keys(etat.dons).sort((a, b) => etat.dons[b] - etat.dons[a])[0]
    joueur.server.tell('§b[Travaux]§r ' + chantier.nom + ' : c\'est fini ! Pendant trois jours, ' + chantier.bonus + '. Plus gros donateur : ' + meilleur + '.')
    mugsmpJournalNoter('travaux', chantier.nom + ', grâce surtout à ' + meilleur)
    etat.actif = etat.numero % MUGSMP_TRAVAUX.length
    etat.fin = mugsmpTravauxMinute() + MUGSMP_TRAVAUX_DUREE
    etat.numero++
    let riches = mugsmpComLire(MUGSMP_COM_RICHES, {})
    let masse = Object.keys(riches).reduce((somme, joueurRiche) => somme + riches[joueurRiche], 0)
    etat.cout = Math.round(masse * MUGSMP_TRAVAUX_FORTUNE / 1000) * 1000
    etat.verse = 0
    etat.dons = {}
  }
  mugsmpComEcrire(MUGSMP_TRAVAUX_ETAT, etat)
  return 1
}

// L'effet est redonné toutes les dix secondes, sans particules.
ServerEvents.tick(event => {
  if (event.server.tickCount % 200 !== 0) return
  let actif = mugsmpTravauxActif(mugsmpTravauxLire())
  if (actif && actif.effet) event.server.runCommandSilent('effect give @a ' + actif.effet + ' 15 0 true')
})

// /travaux : le chantier. /travaux donner montant : participer.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  const Arguments = event.arguments
  event.register(
    Commands.literal('travaux')
      .executes(contexte => {
        let etat = mugsmpTravauxLire()
        let dire = ligne => contexte.source.sendSystemMessage(Text.of(ligne))
        let actif = mugsmpTravauxActif(etat)
        if (actif) dire('§b[Travaux]§r Bonus en cours : ' + actif.bonus + ', encore ' + Math.ceil((etat.fin - mugsmpTravauxMinute()) / 60) + ' h.')
        let chantier = MUGSMP_TRAVAUX[etat.numero % MUGSMP_TRAVAUX.length]
        dire('§b[Travaux]§r ' + (actif ? 'Prochain chantier : ' : '') + chantier.nom + ', ' + etat.verse + ' sur ' + mugsmpTravauxCout(etat) + ' dinars.')
        dire('Une fois fini, pendant trois jours ' + chantier.bonus + '. Pour participer : §e/travaux donner montant§r')
        return 1
      })
      .then(
        Commands.literal('donner').then(
          Commands.argument('montant', Arguments.INTEGER.create(event)).executes(contexte => {
            let joueur = contexte.source.getPlayer()
            let montant = Number(Arguments.INTEGER.getResult(contexte, 'montant'))
            return joueur && montant > 0 ? mugsmpTravauxDonner(joueur, montant) : 0
          })
        )
      )
  )
})
