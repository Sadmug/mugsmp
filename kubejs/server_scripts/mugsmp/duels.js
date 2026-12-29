// MugSMP - duels avec mise.
//
// /duel pseudo montant propose un duel, l'autre répond /duel accepter ou
// /duel refuser. Les deux mises sont prises au départ et le gagnant prend tout.
// Le coup qui devait tuer ne tue pas : personne ne perd ses affaires, et les
// primes ne comptent pas. Un autre ennemi peut toujours tuer pour de vrai.
//
// Les mises en cours sont écrites sur le disque : après une panne, elles sont
// rendues au démarrage.

const MUGSMP_DUELS_ETAT = 'kubejs/config/mugsmp-duels.json'
// Temps pour répondre et durée maximum, en secondes.
const MUGSMP_DUELS_REPONSE = 60
const MUGSMP_DUELS_DUREE = 300
const MUGSMP_DUELS_DECOMPTE = 5
// Distance maximum pour commencer, puis pour rester en duel, en blocs.
const MUGSMP_DUELS_DEPART = 32
const MUGSMP_DUELS_FUITE = 80

// Demandes par joueur invité, et duels en cours.
let mugsmpDuelsDemandes = {}
let mugsmpDuelsActifs = []
let mugsmpDuelsPanne = false
// Derniers perdants, pour que leur prime ne soit pas payée dans la foulée.
let mugsmpDuelsPerdants = {}

function mugsmpDuelsJoueur(serveur, nom) {
  let trouve = null
  serveur.players.forEach(joueur => { if (String(joueur.username) === nom) trouve = joueur })
  return trouve
}

function mugsmpDuelsDe(nom) {
  return mugsmpDuelsActifs.filter(duel => duel.a === nom || duel.b === nom)[0] || null
}

function mugsmpDuelsEnregistrer() {
  mugsmpComEcrire(MUGSMP_DUELS_ETAT, mugsmpDuelsActifs.map(duel => ({ a: duel.a, b: duel.b, mise: duel.mise })))
}

function mugsmpDuelsRetirer(duel) {
  mugsmpDuelsActifs = mugsmpDuelsActifs.filter(autre => autre !== duel)
  mugsmpDuelsEnregistrer()
}

function mugsmpDuelsProches(un, deux, distance) {
  if (String(un.level.dimension) !== String(deux.level.dimension)) return false
  let dx = un.x - deux.x
  let dy = un.y - deux.y
  let dz = un.z - deux.z
  return dx * dx + dy * dy + dz * dz <= distance * distance
}

// Ce qui empêche ce joueur de se battre, ou une chaîne vide.
// Ces armures arrêtent presque tous les coups : le duel finirait toujours en match nul.
const MUGSMP_DUELS_ARMURES = /^(mekanism:mekasuit_|advanced_ae:quantum_|draconicevolution:)/

function mugsmpDuelsArmure(joueur) {
  return [joueur.getHeadArmorItem(), joueur.getChestArmorItem(), joueur.getLegsArmorItem(), joueur.getFeetArmorItem()]
    .some(objet => objet && MUGSMP_DUELS_ARMURES.test(String(objet.id)))
}

function mugsmpDuelsRefus(joueur) {
  if (joueur.isCreative() || joueur.isSpectator() || !joueur.isAlive()) return 'n\'est pas en état de se battre'
  if (mugsmpDuelsArmure(joueur)) return 'porte une armure interdite en duel (MekaSuit, quantique ou Draconic)'
  return mugsmpDuelsDe(String(joueur.username)) ? 'est déjà en duel' : ''
}

function mugsmpDuelsProposer(joueur, cible, mise) {
  let nom = String(joueur.username)
  let autre = String(cible.username)
  let dire = texte => { joueur.tell('§c[Duel]§r ' + texte); return 0 }
  if (nom === autre) return dire('Tu ne peux pas te battre contre toi-même.')
  if (!Number.isSafeInteger(mise) || mise < 0) return dire('Cette mise n\'est pas valable.')
  if (mugsmpDuelsArmure(joueur)) return dire('Enlève d\'abord ton armure : MekaSuit, armure quantique et Draconic sont interdites en duel.')
  if (mugsmpDuelsRefus(joueur)) return dire('Tu ne peux pas proposer de duel maintenant.')
  if (mugsmpDuelsRefus(cible)) return dire(autre + ' ' + mugsmpDuelsRefus(cible) + '.')
  if (!mugsmpDuelsProches(joueur, cible, MUGSMP_DUELS_DEPART)) return dire('Rapproche-toi de ' + autre + ' : ' + MUGSMP_DUELS_DEPART + ' blocs au plus.')
  mugsmpDuelsDemandes[autre] = { de: nom, mise: mise, fin: joueur.server.tickCount + MUGSMP_DUELS_REPONSE * 20 }
  let enjeu = mise > 0 ? 'pour ' + mise + ' dinars chacun' : 'sans mise'
  joueur.tell('§c[Duel]§r Défi envoyé à ' + autre + ', ' + enjeu + '.')
  cible.tell('§c[Duel]§r ' + nom + ' te défie, ' + enjeu + '. Tu ne perdras pas tes affaires. §e/duel accepter§r ou §e/duel refuser§r (' + MUGSMP_DUELS_REPONSE + ' secondes).')
  return 1
}

function mugsmpDuelsRepondre(joueur, accepte) {
  let nom = String(joueur.username)
  let serveur = joueur.server
  let demande = mugsmpDuelsDemandes[nom]
  delete mugsmpDuelsDemandes[nom]
  let dire = texte => { joueur.tell('§c[Duel]§r ' + texte); return 0 }
  if (!demande || serveur.tickCount > demande.fin) return dire('Personne ne t\'attend.')
  let adversaire = mugsmpDuelsJoueur(serveur, demande.de)
  if (!adversaire) return dire(demande.de + ' n\'est plus là.')
  if (!accepte) {
    adversaire.tell('§c[Duel]§r ' + nom + ' refuse ton défi.')
    return dire('Défi refusé.')
  }
  if (mugsmpDuelsRefus(joueur)) return dire('Tu ne peux pas te battre maintenant.')
  if (mugsmpDuelsRefus(adversaire)) return dire(demande.de + ' ' + mugsmpDuelsRefus(adversaire) + '.')
  if (!mugsmpDuelsProches(joueur, adversaire, MUGSMP_DUELS_DEPART)) return dire('Vous êtes trop loin l\'un de l\'autre.')
  if (demande.mise > 0) {
    if (!mugsmpComPayer(joueur, demande.mise)) return dire('Il te faut ' + demande.mise + ' dinars.')
    if (!mugsmpComPayer(adversaire, demande.mise)) {
      mugsmpComVerser(joueur, demande.mise)
      adversaire.tell('§c[Duel]§r Tu n\'as plus les ' + demande.mise + ' dinars de la mise.')
      return dire(demande.de + ' n\'a plus de quoi payer. Ta mise est rendue.')
    }
  }
  let debut = serveur.tickCount + MUGSMP_DUELS_DECOMPTE * 20
  mugsmpDuelsActifs.push({ a: demande.de, b: nom, mise: demande.mise, debut: debut, fin: debut + MUGSMP_DUELS_DUREE * 20, lance: false })
  mugsmpDuelsEnregistrer()
  serveur.tell('§c[Duel]§r ' + demande.de + ' contre ' + nom + (demande.mise > 0 ? ', ' + demande.mise * 2 + ' dinars en jeu !' : ' !') + ' Début dans ' + MUGSMP_DUELS_DECOMPTE + ' secondes.')
  return 1
}

function mugsmpDuelsGagner(serveur, duel, gagnant, raison) {
  let perdant = duel.a === gagnant ? duel.b : duel.a
  mugsmpDuelsRetirer(duel)
  mugsmpDuelsPerdants[perdant] = { contre: gagnant, fin: serveur.tickCount + 200 }
  let gain = duel.mise * 2
  if (gain > 0) mugsmpComVerserNom(serveur, gagnant, gain)
  serveur.tell('§c[Duel]§r ' + gagnant + ' bat ' + perdant + raison + (gain > 0 ? ' et empoche ' + gain + ' dinars !' : ' !'))
  mugsmpJournalNoter('duels', gagnant + ' a battu ' + perdant + (gain > 0 ? ' pour ' + gain + ' dinars' : ''))
}

// Vrai si cette mort est la suite d'un duel fini il y a moins de dix secondes.
function mugsmpDuelsSuite(serveur, victime, tueur) {
  let dernier = mugsmpDuelsPerdants[victime]
  return !!dernier && dernier.contre === tueur && serveur.tickCount <= dernier.fin
}

function mugsmpDuelsNul(serveur, duel, raison) {
  mugsmpDuelsRetirer(duel)
  if (duel.mise > 0) [duel.a, duel.b].forEach(nom => mugsmpComVerserNom(serveur, nom, duel.mise))
  serveur.tell('§c[Duel]§r ' + duel.a + ' contre ' + duel.b + ' : ' + raison + (duel.mise > 0 ? ' Les mises sont rendues.' : ''))
}

// En dernier (« lowest ») : aucun autre mod ne peut remonter les dégâts ensuite.
// Dégâts après l'armure, juste avant de retirer la vie : le coup fatal s'arrête ici.
// Une erreur dans cet événement remonterait au jeu, d'où le try.
NativeEvents.onEvent('lowest', 'net.neoforged.neoforge.event.entity.living.LivingDamageEvent$Pre', event => {
  if (mugsmpDuelsActifs.length === 0 || mugsmpDuelsPanne) return
  try {
    let victime = event.getEntity()
    if (!victime.isPlayer()) return
    let nom = String(victime.username)
    let duel = mugsmpDuelsDe(nom)
    if (!duel) return
    // Tombé dans le vide : le sauver sur place ne servirait à rien.
    if (String(event.getSource().getType()) === 'outOfWorld') return
    let adversaire = duel.a === nom ? duel.b : duel.a
    let auteur = event.getSource().getActual()
    // Chute, feu ou poison : le jeu retient cinq secondes le dernier joueur qui a frappé.
    if (!auteur) auteur = victime.getKillCredit()
    if (!auteur || !auteur.isPlayer() || String(auteur.username) !== adversaire) return
    let serveur = victime.server
    if (serveur.tickCount < duel.debut) {
      event.setNewDamage(0)
      return
    }
    if (event.getNewDamage() < victime.getHealth() + victime.getAbsorptionAmount()) return
    event.setNewDamage(0)
    ;[victime, mugsmpDuelsJoueur(serveur, adversaire)].forEach(joueur => {
      if (!joueur) return
      joueur.setHealth(joueur.getMaxHealth())
      joueur.clearFire()
      // De quoi survivre à la fin de la chute ou du poison.
      serveur.runCommandSilent('effect give ' + joueur.username + ' minecraft:resistance 5 4 true')
    })
    mugsmpDuelsGagner(serveur, duel, adversaire, '')
  } catch (erreur) {
    mugsmpDuelsPanne = true
    console.error('MugSMP : duels coupés. ' + erreur)
  }
})

// Mort pour de vrai (vide, créature, autre joueur) : l'adversaire gagne.
EntityEvents.death(event => {
  if (mugsmpDuelsActifs.length === 0 || !event.entity.isPlayer()) return
  let nom = String(event.entity.username)
  let duel = mugsmpDuelsDe(nom)
  if (duel) mugsmpDuelsGagner(event.server, duel, duel.a === nom ? duel.b : duel.a, ', mort en plein duel,')
})

PlayerEvents.loggedOut(event => {
  let nom = String(event.player.username)
  delete mugsmpDuelsDemandes[nom]
  let duel = mugsmpDuelsDe(nom)
  if (duel) mugsmpDuelsGagner(event.server, duel, duel.a === nom ? duel.b : duel.a, ', parti en plein duel,')
})

ServerEvents.tick(event => {
  if (mugsmpDuelsActifs.length === 0 || event.server.tickCount % 20 !== 0) return
  let serveur = event.server
  mugsmpDuelsActifs.slice().forEach(duel => {
    let a = mugsmpDuelsJoueur(serveur, duel.a)
    let b = mugsmpDuelsJoueur(serveur, duel.b)
    if (mugsmpDuelsPanne || !a || !b) return mugsmpDuelsNul(serveur, duel, 'duel annulé.')
    if (!duel.lance && serveur.tickCount >= duel.debut) {
      duel.lance = true
      ;[a, b].forEach(joueur => joueur.tell('§c[Duel]§r §lC\'est parti !'))
    }
    if (!mugsmpDuelsProches(a, b, MUGSMP_DUELS_FUITE)) return mugsmpDuelsNul(serveur, duel, 'trop loin l\'un de l\'autre, match nul.')
    if (mugsmpDuelsArmure(a) || mugsmpDuelsArmure(b)) return mugsmpDuelsNul(serveur, duel, 'armure interdite, match nul.')
    if (serveur.tickCount >= duel.fin) mugsmpDuelsNul(serveur, duel, 'temps écoulé, match nul.')
  })
})

// Arrêt normal : tout est rendu avant que les joueurs soient déconnectés.
ServerEvents.unloaded(event => {
  mugsmpDuelsActifs.slice().forEach(duel => mugsmpDuelsNul(event.server, duel, 'le serveur s\'arrête.'))
})

// Panne : les mises restées dans le fichier sont dues aux joueurs.
ServerEvents.loaded(() => {
  let restes = mugsmpComLire(MUGSMP_DUELS_ETAT, [])
  if (restes.length === 0) return
  restes.forEach(duel => {
    if (duel.mise > 0) [duel.a, duel.b].forEach(nom => mugsmpComDevoir(nom, duel.mise))
  })
  mugsmpComEcrire(MUGSMP_DUELS_ETAT, [])
})

ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  const Arguments = event.arguments
  let proposer = avecMise => contexte => {
    let joueur = contexte.source.getPlayer()
    if (!joueur) return 0
    let mise = avecMise ? Number(Arguments.INTEGER.getResult(contexte, 'montant')) : 0
    return mugsmpDuelsProposer(joueur, Arguments.PLAYER.getResult(contexte, 'joueur'), mise)
  }
  let repondre = accepte => contexte => {
    let joueur = contexte.source.getPlayer()
    return joueur ? mugsmpDuelsRepondre(joueur, accepte) : 0
  }
  event.register(
    Commands.literal('duel')
      .executes(contexte => {
        contexte.source.sendSystemMessage(Text.of('§c[Duel]§r §e/duel pseudo montant§r : le gagnant prend les deux mises, et personne ne perd ses affaires.'))
        return 1
      })
      .then(Commands.literal('accepter').executes(repondre(true)))
      .then(Commands.literal('refuser').executes(repondre(false)))
      .then(
        Commands.literal('abandonner').executes(contexte => {
          let joueur = contexte.source.getPlayer()
          let nom = joueur ? String(joueur.username) : ''
          let duel = mugsmpDuelsDe(nom)
          if (!duel) return 0
          mugsmpDuelsGagner(contexte.source.server, duel, duel.a === nom ? duel.b : duel.a, ' par abandon')
          return 1
        })
      )
      .then(
        Commands.argument('joueur', Arguments.PLAYER.create(event))
          .executes(proposer(false))
          .then(Commands.argument('montant', Arguments.INTEGER.create(event)).executes(proposer(true)))
      )
  )
})
