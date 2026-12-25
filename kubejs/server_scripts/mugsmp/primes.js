// MugSMP - primes sur les joueurs.
//
// /prime pseudo montant met une tête à prix, payée tout de suite. Plusieurs
// joueurs peuvent ajouter à la même prime. Celui qui tue la cible touche tout.

const MUGSMP_PRIMES_ETAT = 'kubejs/config/mugsmp-primes.json'
// Montant minimum, en dinars.
const MUGSMP_PRIMES_MINIMUM = 100

function mugsmpPrimesMettre(joueur, cible, montant) {
  let nom = String(cible.username)
  if (nom === String(joueur.username)) {
    joueur.tell('§c[Prime]§r Tu ne peux pas mettre ta propre tête à prix.')
    return 0
  }
  if (montant < MUGSMP_PRIMES_MINIMUM) {
    joueur.tell('§c[Prime]§r Une prime commence à ' + MUGSMP_PRIMES_MINIMUM + ' dinars.')
    return 0
  }
  if (!mugsmpComPayer(joueur, montant)) {
    joueur.tell('§c[Prime]§r Tu n\'as pas ' + montant + ' dinars dans tes poches et à la banque.')
    return 0
  }
  let primes = mugsmpComLire(MUGSMP_PRIMES_ETAT, {})
  primes[nom] = (primes[nom] || 0) + montant
  mugsmpComEcrire(MUGSMP_PRIMES_ETAT, primes)
  joueur.server.tell('§c[Prime]§r ' + joueur.username + ' met ' + montant + ' dinars sur la tête de ' + nom + '. Total : §e' + primes[nom] + '§r dinars.')
  return 1
}

EntityEvents.death(event => {
  if (!event.entity.isPlayer()) return
  let auteur = event.source ? event.source.getActual() : null
  // Mort par le feu, le poison ou une chute : le jeu retient cinq secondes le dernier joueur qui l'a frappé.
  if (!auteur || !auteur.isPlayer()) auteur = event.entity.getKillCredit()
  if (!auteur || !auteur.isPlayer()) return
  let victime = String(event.entity.username)
  let tueur = String(auteur.username)
  if (victime === tueur || mugsmpDuelsSuite(event.server, victime, tueur)) return
  let primes = mugsmpComLire(MUGSMP_PRIMES_ETAT, {})
  if (!primes[victime]) return
  let somme = primes[victime]
  delete primes[victime]
  mugsmpComEcrire(MUGSMP_PRIMES_ETAT, primes)
  mugsmpComVerserNom(event.server, tueur, somme)
  event.server.tell('§c[Prime]§r ' + tueur + ' a eu ' + victime + ' et empoche ' + somme + ' dinars !')
  mugsmpJournalNoter('primes', tueur + ' a eu ' + victime + ' pour ' + somme + ' dinars')
})

// /prime : têtes mises à prix.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  const Arguments = event.arguments
  event.register(
    Commands.literal('prime')
      .executes(contexte => {
        let primes = mugsmpComLire(MUGSMP_PRIMES_ETAT, {})
        let noms = Object.keys(primes).sort((a, b) => primes[b] - primes[a])
        contexte.source.sendSystemMessage(Text.of(noms.length ? '§cTêtes mises à prix :' : 'Aucune prime. Pour en mettre une : /prime pseudo montant'))
        noms.forEach(nom => contexte.source.sendSystemMessage(Text.of('- ' + nom + ' : §e' + primes[nom] + '§r dinars')))
        return 1
      })
      .then(
        Commands.literal('retirer')
          .requires(source => source.hasPermission(2))
          .then(
            Commands.argument('nom', Arguments.WORD.create(event)).executes(contexte => {
              let nom = String(Arguments.WORD.getResult(contexte, 'nom'))
              let primes = mugsmpComLire(MUGSMP_PRIMES_ETAT, {})
              if (!primes[nom]) {
                contexte.source.sendSystemMessage(Text.of('Aucune prime sur ' + nom + '.'))
                return 0
              }
              let somme = primes[nom]
              delete primes[nom]
              mugsmpComEcrire(MUGSMP_PRIMES_ETAT, primes)
              contexte.source.sendSystemMessage(Text.of('Prime de ' + somme + ' dinars sur ' + nom + ' retirée. À rendre à la main.'))
              return 1
            })
          )
      )
      .then(
        Commands.argument('joueur', Arguments.PLAYER.create(event)).then(
          Commands.argument('montant', Arguments.INTEGER.create(event)).executes(contexte => {
            let joueur = contexte.source.getPlayer()
            if (!joueur) return 0
            return mugsmpPrimesMettre(joueur, Arguments.PLAYER.getResult(contexte, 'joueur'), Number(Arguments.INTEGER.getResult(contexte, 'montant')))
          })
        )
      )
  )
})
