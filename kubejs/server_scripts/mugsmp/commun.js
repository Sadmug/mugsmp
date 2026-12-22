// MugSMP - outils partagés par les scripts d'argent et de rendez-vous.
// Tous les fichiers de ce dossier partagent les mêmes noms : ces fonctions
// s'utilisent directement dans les autres.

// Heure du serveur : décalage avec l'heure universelle (1 = Algérie).
const MUGSMP_COM_DECALAGE = 1

const MUGSMP_COM_DUS = 'kubejs/config/mugsmp-dus.json'
const MUGSMP_COM_RICHES = 'kubejs/config/mugsmp-riches.json'
const MUGSMP_COM_PIECES = [['sun', 4096], ['crown', 512], ['cog', 64], ['sprocket', 16], ['bevel', 8], ['spur', 1]]

// jour et semaine sont des numéros qui augmentent ; la semaine change le lundi.
// jourSemaine : 0 dimanche, 1 lundi, ... 6 samedi.
function mugsmpComTemps() {
  let minutes = Math.floor(Date.now() / 60000) + MUGSMP_COM_DECALAGE * 60
  let jour = Math.floor(minutes / 1440)
  return { jour: jour, semaine: Math.floor((jour + 3) / 7), jourSemaine: (jour + 4) % 7, minute: minutes % 1440 }
}

function mugsmpComPalier() {
  let etat = JsonIO.read('kubejs/config/mugsmp-etat.json')
  return etat && etat.palier ? Number(etat.palier) : 1
}

function mugsmpComLire(chemin, defaut) {
  let lu = null
  try {
    lu = JsonIO.read(chemin)
  } catch (erreur) {
    lu = null
  }
  return lu && lu.donnees ? JSON.parse(String(lu.donnees)) : defaut
}

function mugsmpComEcrire(chemin, etat) {
  JsonIO.write(chemin, { donnees: JSON.stringify(etat) })
}

function mugsmpComVerser(joueur, somme) {
  let reste = somme
  MUGSMP_COM_PIECES.forEach(piece => {
    let nombre = Math.floor(reste / piece[1])
    reste -= nombre * piece[1]
    while (nombre > 0) {
      let paquet = Math.min(nombre, 64)
      joueur.give(Item.of('numismatics:' + piece[0], paquet))
      nombre -= paquet
    }
  })
}

// Verse à un joueur même absent : il touchera l'argent à sa connexion.
function mugsmpComVerserNom(serveur, nom, somme) {
  let present = null
  serveur.players.forEach(joueur => {
    if (String(joueur.username) === nom) present = joueur
  })
  if (present) {
    mugsmpComVerser(present, somme)
    return
  }
  let dus = mugsmpComLire(MUGSMP_COM_DUS, {})
  dus[nom] = (dus[nom] || 0) + somme
  mugsmpComEcrire(MUGSMP_COM_DUS, dus)
}

function mugsmpComCompte(joueur) {
  try {
    return Java.loadClass('dev.ithundxr.createnumismatics.Numismatics').BANK.getAccount(joueur)
  } catch (erreur) {
    return null
  }
}

function mugsmpComPoche(joueur) {
  let total = 0
  for (let i = 0; i < 36; i++) {
    let pile = joueur.inventory.getItem(i)
    if (pile.isEmpty()) continue
    let id = String(pile.id)
    MUGSMP_COM_PIECES.forEach(piece => {
      if (id === 'numismatics:' + piece[0]) total += piece[1] * pile.getCount()
    })
  }
  return total
}

// Prend l'argent dans les poches, puis à la banque. Faux si le joueur n'a pas assez.
function mugsmpComPayer(joueur, somme) {
  let poche = mugsmpComPoche(joueur)
  let compte = poche < somme ? mugsmpComCompte(joueur) : null
  let banque = compte ? compte.getBalance() : 0
  if (poche + banque < somme) return false
  for (let i = 0; i < 36; i++) {
    let pile = joueur.inventory.getItem(i)
    if (pile.isEmpty()) continue
    let id = String(pile.id)
    if (MUGSMP_COM_PIECES.some(piece => id === 'numismatics:' + piece[0])) pile.shrink(pile.getCount())
  }
  if (poche >= somme) {
    mugsmpComVerser(joueur, poche - somme)
  } else {
    compte.setBalance(banque - (somme - poche))
    compte.markDirty()
  }
  return true
}

PlayerEvents.loggedIn(event => {
  let nom = String(event.player.username)
  let dus = mugsmpComLire(MUGSMP_COM_DUS, {})
  if (!dus[nom]) return
  let somme = dus[nom]
  delete dus[nom]
  mugsmpComEcrire(MUGSMP_COM_DUS, dus)
  mugsmpComVerser(event.player, somme)
  event.player.tell('§6[Argent]§r Tu as reçu ' + somme + ' dinars pendant ton absence.')
})

// Classement : poches et banque, relevées chaque minute et au départ.
function mugsmpComRelever(joueurs) {
  let riches = mugsmpComLire(MUGSMP_COM_RICHES, {})
  joueurs.forEach(joueur => {
    if (joueur.isCreative() || joueur.isSpectator()) return
    let compte = mugsmpComCompte(joueur)
    riches[String(joueur.username)] = mugsmpComPoche(joueur) + (compte ? compte.getBalance() : 0)
  })
  mugsmpComEcrire(MUGSMP_COM_RICHES, riches)
}

ServerEvents.tick(event => {
  if (event.server.tickCount % 1200 !== 0 || event.server.getPlayerCount() === 0) return
  mugsmpComRelever(event.server.players)
})

PlayerEvents.loggedOut(event => mugsmpComRelever([event.player]))

// /riches : les cinq plus grosses fortunes.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(
    Commands.literal('riches').executes(contexte => {
      let riches = mugsmpComLire(MUGSMP_COM_RICHES, {})
      let noms = Object.keys(riches).filter(nom => riches[nom] > 0).sort((a, b) => riches[b] - riches[a]).slice(0, 5)
      contexte.source.sendSystemMessage(Text.of('§6Les plus riches du serveur (poches et banque) :'))
      noms.forEach((nom, rang) => contexte.source.sendSystemMessage(Text.of((rang + 1) + '. ' + nom + ' : §e' + riches[nom] + '§r dinars')))
      if (noms.length === 0) contexte.source.sendSystemMessage(Text.of('Personne pour l\'instant, tout le monde est fauché.'))
      return 1
    })
  )
})
