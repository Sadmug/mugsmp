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
  let etat = mugsmpComOuvrir('kubejs/config/mugsmp-etat.json')
  return etat && etat.palier ? Number(etat.palier) : 1
}

// Chaque état est écrit deux fois, la copie d'abord : si une panne coupe un
// fichier en deux, l'autre est encore bon.
function mugsmpComCopie(chemin) {
  return chemin.replace('.json', '-copie.json')
}

// Le disque n'est lu qu'une fois par fichier : ensuite, tout vient de la mémoire.
// Modifier un de ces fichiers à la main demande donc que le serveur soit arrêté.
//
// Quand on crée un monde solo, KubeJS garde deux copies des scripts : une pour
// les commandes, une pour le reste. Un numéro commun, créé dans
// startup_scripts, leur dit quand l'autre a écrit ; le fichier est alors relu.
let mugsmpComMemoire = {}
let mugsmpComVues = {}

function mugsmpComNumero(chemin) {
  return global.mugsmpEcrits ? Number(global.mugsmpEcrits[chemin] || 0) : 0
}

function mugsmpComOuvrir(chemin) {
  let numero = mugsmpComNumero(chemin)
  if (mugsmpComMemoire[chemin] === undefined || mugsmpComVues[chemin] !== numero) {
    mugsmpComMemoire[chemin] = mugsmpComDisque(chemin) || null
    mugsmpComVues[chemin] = numero
  }
  return mugsmpComMemoire[chemin]
}

function mugsmpComDisque(chemin) {
  let lu = null
  try {
    lu = JsonIO.read(chemin)
  } catch (erreur) {
    lu = null
  }
  if (lu) return lu
  try {
    lu = JsonIO.read(mugsmpComCopie(chemin))
  } catch (erreur) {
    lu = null
  }
  if (lu) console.warn('MugSMP : ' + chemin + ' est abîmé ou absent, la copie est utilisée.')
  return lu
}

function mugsmpComGarder(chemin, objet) {
  mugsmpComMemoire[chemin] = JSON.parse(JSON.stringify(objet))
  JsonIO.write(mugsmpComCopie(chemin), objet)
  JsonIO.write(chemin, objet)
  if (global.mugsmpEcrits) global.mugsmpEcrits[chemin] = mugsmpComNumero(chemin) + 1
  mugsmpComVues[chemin] = mugsmpComNumero(chemin)
}

// Un état écrit par une version plus ancienne reçoit les champs qui lui manquent.
function mugsmpComLire(chemin, defaut) {
  let lu = mugsmpComOuvrir(chemin)
  if (!lu || !lu.donnees) return defaut
  let etat = JSON.parse(String(lu.donnees))
  if (!defaut || Array.isArray(etat)) return etat
  Object.keys(defaut).forEach(cle => {
    if (etat[cle] === undefined) etat[cle] = defaut[cle]
  })
  return etat
}

function mugsmpComEcrire(chemin, etat) {
  mugsmpComGarder(chemin, { donnees: JSON.stringify(etat) })
}

// Vrai pour un joueur qui n'a pas encore lu l'accueil : on lui épargne le reste.
function mugsmpComNouveau(joueur) {
  return !joueur.persistentData.getBoolean('mugsmpAccueil')
}

// Travail régulier par joueur, étalé pour que douze joueurs ne tombent pas tous
// sur le même instant. Vrai une fois toutes les "periode" (multiple de 5) ticks.
let mugsmpComDecalages = {}

function mugsmpComMoment(serveur, joueur, periode) {
  let tick = serveur.tickCount
  if (tick % 5 !== 0) return false
  let nom = String(joueur.username)
  // 35 : les vingt premiers joueurs tombent tous sur un instant différent.
  if (mugsmpComDecalages[nom] === undefined) mugsmpComDecalages[nom] = Object.keys(mugsmpComDecalages).length * 35
  return (tick + mugsmpComDecalages[nom]) % periode === 0
}

// Un mort perdrait l'argent avec son inventaire : il le touche en réapparaissant.
// Sac presque plein : l'argent va à la banque au lieu de tomber par terre.
function mugsmpComVerser(joueur, somme) {
  if (somme <= 0) return
  let libres = 0
  for (let i = 0; i < 36; i++) if (joueur.inventory.getItem(i).isEmpty()) libres++
  if (!joueur.isAlive()) {
    mugsmpComDevoir(String(joueur.username), somme)
    return
  }
  if (joueur.isFake() || libres < Math.ceil(somme / 262144) + 5) {
    let compte = mugsmpComCompte(joueur)
    if (compte) {
      compte.deposit(somme)
      joueur.tell('§6[Argent]§r ' + somme + ' dinars posés sur ton compte en banque.')
      return
    }
  }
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
  mugsmpComDevoir(nom, somme)
}

function mugsmpComDevoir(nom, somme) {
  let dus = mugsmpComLire(MUGSMP_COM_DUS, {})
  dus[nom] = (dus[nom] || 0) + somme
  mugsmpComEcrire(MUGSMP_COM_DUS, dus)
}

function mugsmpComCompte(joueur) {
  try {
    // Par identifiant : avec le joueur lui-même, deux méthodes conviennent et KubeJS refuse de choisir.
    return Java.loadClass('dev.ithundxr.createnumismatics.Numismatics').BANK.getAccount(joueur.getUuid())
  } catch (erreur) {
    console.error('[MugSMP] banque illisible : ' + erreur)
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
  if (!Number.isSafeInteger(somme) || somme <= 0) return false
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

function mugsmpComRegler(joueur) {
  if (!joueur.isAlive()) return
  let nom = String(joueur.username)
  let dus = mugsmpComLire(MUGSMP_COM_DUS, {})
  let somme = dus[nom] || 0
  if (somme <= 0) return
  delete dus[nom]
  mugsmpComEcrire(MUGSMP_COM_DUS, dus)
  mugsmpComVerser(joueur, somme)
  joueur.tell('§6[Argent]§r Tu as reçu ' + somme + ' dinars pendant ton absence.')
}

PlayerEvents.loggedIn(event => mugsmpComRegler(event.player))
PlayerEvents.respawned(event => mugsmpComRegler(event.player))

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
