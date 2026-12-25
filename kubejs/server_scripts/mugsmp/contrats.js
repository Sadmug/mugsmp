// MugSMP - contrat de la semaine.
//
// Un objectif commun à tout le serveur, renouvelé chaque lundi. Les joueurs
// donnent les objets avec /contrat donner. Quand l'objectif est atteint, chaque
// joueur qui a assez participé est payé, même s'il est hors ligne (il touche
// alors son argent à la connexion). Un contrat terminé en avance laisse la
// place au suivant le lundi.
//
// L'état est gardé dans kubejs/config/mugsmp-contrats.json.

const MUGSMP_CONTRATS_ETAT = 'kubejs/config/mugsmp-contrats.json'

// Paye par participant, en pièces de 64 dinars, selon le palier du contrat.
const MUGSMP_CONTRATS_PAYE = { 1: 8, 2: 16, 3: 24, 4: 32 }

// Part de l'objectif à donner pour être payé (0.02 = 2 %).
const MUGSMP_CONTRATS_PART = 0.02

// Part du prix de base payée pour chaque objet donné, en plus de la prime.
const MUGSMP_CONTRATS_VALEUR = 0.4

// Un contrat n'est proposé qu'à partir de son palier. "genre" : on évite deux
// contrats de suite du même genre. Sans genre, c'est de l'industrie.
const MUGSMP_CONTRATS = [
  { palier: 1, genre: 'cuisine', objet: 'minecraft:bread', nom: 'pains', total: 512 },
  { palier: 1, objet: 'minecraft:iron_ingot', nom: 'lingots de fer', total: 768 },
  { palier: 1, objet: 'create:andesite_alloy', nom: 'alliages d\'andésite', total: 768 },
  { palier: 1, genre: 'construction', objet: 'minecraft:stone_bricks', nom: 'pierres taillées', total: 3000 },
  { palier: 1, objet: 'minecraft:coal', nom: 'charbons', total: 1500 },
  { palier: 1, genre: 'construction', objet: 'minecraft:glass', nom: 'blocs de verre', total: 1500 },
  { palier: 1, objet: 'create:zinc_ingot', nom: 'lingots de zinc', total: 512 },
  { palier: 1, genre: 'cuisine', objet: 'farmersdelight:vegetable_soup', nom: 'soupes de légumes', total: 128 },
  { palier: 1, genre: 'cuisine', objet: 'farmersdelight:mixed_salad', nom: 'salades composées', total: 128 },
  { palier: 1, genre: 'peche', objet: 'minecraft:cod', nom: 'morues crues', total: 192, prix: 30 },
  { palier: 1, genre: 'peche', objet: 'minecraft:salmon', nom: 'saumons crus', total: 128, prix: 35 },
  { palier: 1, genre: 'construction', objet: 'minecraft:bricks', nom: 'blocs de briques', total: 768, prix: 12 },
  { palier: 1, genre: 'construction', objet: 'minecraft:lantern', nom: 'lanternes', total: 256, prix: 25 },
  { palier: 2, objet: 'create:brass_ingot', nom: 'lingots de laiton', total: 1000 },
  { palier: 2, objet: 'tfmg:steel_ingot', nom: 'lingots d\'acier', total: 600 },
  { palier: 2, objet: 'create:electron_tube', nom: 'tubes électroniques', total: 256, prix: 90 },
  { palier: 2, objet: 'minecraft:quartz', nom: 'quartz du Nether', total: 1500, prix: 20 },
  { palier: 2, genre: 'cuisine', objet: 'create:sweet_roll', nom: 'roulés sucrés', total: 256 },
  { palier: 2, objet: 'create:precision_mechanism', nom: 'mécanismes de précision', total: 48 },
  { palier: 2, genre: 'cuisine', objet: 'farmersdelight:beef_stew', nom: 'ragoûts de bœuf', total: 96 },
  { palier: 2, genre: 'peche', objet: 'minecraft:tropical_fish', nom: 'poissons tropicaux', total: 96, prix: 60 },
  { palier: 2, genre: 'construction', objet: 'minecraft:deepslate_bricks', nom: 'briques d\'ardoise des abîmes', total: 2000, prix: 3 },
  { palier: 3, objet: 'tfmg:aluminum_ingot', nom: 'lingots d\'aluminium', total: 800, prix: 110 },
  { palier: 3, objet: 'tfmg:plastic_sheet', nom: 'plaques de plastique', total: 500, prix: 90 },
  { palier: 3, objet: 'tfmg:cast_iron_ingot', nom: 'lingots de fonte', total: 800, prix: 100 },
  { palier: 3, objet: 'create:sturdy_sheet', nom: 'tôles robustes', total: 256, prix: 200 },
  { palier: 3, genre: 'cuisine', objet: 'farmersdelight:pasta_with_meatballs', nom: 'pâtes aux boulettes', total: 128, prix: 220 },
  { palier: 3, genre: 'peche', objet: 'minecraft:pufferfish', nom: 'poissons-globes', total: 64, prix: 90 },
  { palier: 3, genre: 'construction', objet: 'minecraft:quartz_block', nom: 'blocs de quartz', total: 512, prix: 60 },
  { palier: 4, objet: 'aether:ambrosium_shard', nom: 'éclats d\'ambrosium', total: 1000, prix: 30 },
  { palier: 4, objet: 'minecraft:shulker_shell', nom: 'carapaces de shulker', total: 64, prix: 400 },
  { palier: 4, genre: 'cuisine', objet: 'farmersdelight:steak_and_potatoes', nom: 'steaks et patates', total: 192, prix: 220 },
  { palier: 4, genre: 'peche', objet: 'minecraft:nautilus_shell', nom: 'coquilles de nautile', total: 32, prix: 200 },
  { palier: 4, genre: 'construction', objet: 'minecraft:purpur_block', nom: 'blocs de purpur', total: 1500, prix: 8 }
]

// Numéro de la semaine, qui change le lundi (le 1er janvier 1970 était un jeudi).
function mugsmpContratSemaine() {
  return mugsmpComTemps().semaine
}

function mugsmpContratLire() {
  let vide = { semaine: 0, objet: '', donne: 0, fini: false, parts: {}, dus: {}, faits: [], genre: '', revele: null, reveles: [] }
  return mugsmpComLire(MUGSMP_CONTRATS_ETAT, vide)
}

function mugsmpContratEcrire(etat) {
  mugsmpComEcrire(MUGSMP_CONTRATS_ETAT, etat)
}

function mugsmpContratFiche(etat) {
  return MUGSMP_CONTRATS.filter(contrat => contrat.objet === etat.objet)[0]
}

function mugsmpContratMinimum(fiche) {
  return Math.ceil(fiche.total * MUGSMP_CONTRATS_PART)
}

function mugsmpContratLignes(etat) {
  let fiche = mugsmpContratFiche(etat)
  if (!fiche) return ['[Contrat] Aucun contrat cette semaine.']
  if (etat.fini) return ['[Contrat] Celui de la semaine est rempli, bravo ! Le prochain arrive lundi.'].concat(mugsmpContratZone(etat))
  return [
    '§6[Contrat]§r Livrer ' + fiche.total + ' ' + fiche.nom + ' : ' + etat.donne + ' sur ' + fiche.total + '.',
    'Paye : ' + MUGSMP_CONTRATS_PAYE[fiche.palier] * 64 + ' dinars par participant, à partir de ' + mugsmpContratMinimum(fiche) + ' donnés. §e/contrat donner§r livre ce que tu as sur toi.',
    'Une fois rempli, tout le serveur apprend où se cache un boss.'
  ].concat(mugsmpContratZone(etat))
}

// Le dernier boss révélé, tant qu'il n'est pas battu.
function mugsmpContratZone(etat) {
  return etat.revele && !mugsmpRepaireVaincu(etat.revele.id) ? ['Boss repéré : ' + etat.revele.texte] : []
}

// Ce que valent les objets donnés, en pièces de 64 dinars.
function mugsmpContratValeur(fiche, nombre) {
  return Math.floor(nombre * (fiche.prix || (MUGSMP_VENTES[fiche.objet] || { prix: 0 }).prix) * MUGSMP_CONTRATS_VALEUR / 64)
}

// Choisit un contrat pas encore fait, au palier actuel d'abord.
function mugsmpContratNouveau(etat) {
  // Contrat pas fini : les dons sont payés quand même, sans la prime.
  let ancien = mugsmpContratFiche(etat)
  if (ancien && !etat.fini) {
    Object.keys(etat.parts).forEach(nom => {
      let valeur = mugsmpContratValeur(ancien, etat.parts[nom])
      if (valeur > 0) etat.dus[nom] = (etat.dus[nom] || 0) + valeur
    })
  }
  let palier = mugsmpComPalier()
  let ouverts = MUGSMP_CONTRATS.filter(contrat => contrat.palier <= palier)
  let neufs = ouverts.filter(contrat => etat.faits.indexOf(contrat.objet) < 0)
  if (neufs.length === 0) {
    etat.faits = []
    neufs = ouverts
  }
  let actuels = neufs.filter(contrat => contrat.palier === palier)
  let choix = actuels.length > 0 ? actuels : neufs
  let varies = choix.filter(contrat => (contrat.genre || 'industrie') !== etat.genre)
  if (varies.length > 0) choix = varies
  let fiche = choix[Math.floor(Math.random() * choix.length)]
  etat.semaine = mugsmpContratSemaine()
  etat.objet = fiche.objet
  etat.genre = fiche.genre || 'industrie'
  etat.donne = 0
  etat.fini = false
  etat.parts = {}
  etat.faits.push(fiche.objet)
}

function mugsmpContratPayer(joueur, etat) {
  let nom = String(joueur.username)
  let du = etat.dus[nom] || 0
  if (du <= 0 || !joueur.isAlive()) return false
  delete etat.dus[nom]
  mugsmpComVerser(joueur, du * 64)
  joueur.tell('§6[Contrat]§r Tu reçois ' + du * 64 + ' dinars pour ta participation.')
  return true
}

function mugsmpContratDonner(joueur) {
  let etat = mugsmpContratLire()
  let fiche = mugsmpContratFiche(etat)
  if (!fiche || etat.fini) {
    mugsmpContratLignes(etat).forEach(ligne => joueur.tell(ligne))
    return 0
  }
  let reste = fiche.total - etat.donne
  let pris = 0
  let sac = joueur.inventory
  for (let i = 0; i < 36 && pris < reste; i++) {
    let pile = sac.getItem(i)
    if (pile.isEmpty() || String(pile.id) !== fiche.objet) continue
    let nombre = Math.min(pile.getCount(), reste - pris)
    pile.shrink(nombre)
    pris += nombre
  }
  if (pris === 0) {
    joueur.tell('§6[Contrat]§r Tu n\'as pas de ' + fiche.nom + ' sur toi.')
    return 0
  }
  let nom = String(joueur.username)
  etat.donne += pris
  etat.parts[nom] = (etat.parts[nom] || 0) + pris
  joueur.tell('§6[Contrat]§r Tu as livré ' + pris + ' ' + fiche.nom + ' (' + etat.donne + ' sur ' + fiche.total + ').')
  if (etat.donne >= fiche.total) {
    etat.fini = true
    let paye = MUGSMP_CONTRATS_PAYE[fiche.palier]
    Object.keys(etat.parts).forEach(participant => {
      let prime = etat.parts[participant] >= mugsmpContratMinimum(fiche) ? paye : 0
      etat.dus[participant] = (etat.dus[participant] || 0) + prime + mugsmpContratValeur(fiche, etat.parts[participant])
    })
    joueur.server.tell('§6[Contrat]§r Contrat rempli : ' + fiche.total + ' ' + fiche.nom + ' livrés ! Les participants sont payés.')
    mugsmpJournalNoter('contrats', fiche.total + ' ' + fiche.nom + ' livrés')
    joueur.server.players.forEach(present => mugsmpContratPayer(present, etat))
    // Les dons et la paye sont enregistrés avant la recherche, qui peut être longue.
    mugsmpContratEcrire(etat)
    let revele = mugsmpRepaireReveler(joueur.server, etat.reveles)
    if (revele) {
      etat.revele = revele
      if (etat.reveles.indexOf(revele.id) < 0) etat.reveles.push(revele.id)
      joueur.server.tell('§6[Contrat]§r En remerciement, un éclaireur parle. ' + revele.texte)
    }
  }
  mugsmpContratEcrire(etat)
  return pris
}

function mugsmpContratRenouveler(serveur, forcer) {
  let etat = mugsmpContratLire()
  if (!forcer && etat.semaine === mugsmpContratSemaine()) return
  mugsmpContratNouveau(etat)
  serveur.players.forEach(present => mugsmpContratPayer(present, etat))
  mugsmpContratEcrire(etat)
  serveur.tell('§6[Contrat]§r Nouveau contrat de la semaine !')
  mugsmpContratLignes(etat).forEach(ligne => serveur.tell(ligne))
}

// La semaine est vérifiée une fois par minute.
ServerEvents.tick(event => {
  if (event.server.tickCount % 1200 !== 0) return
  mugsmpContratRenouveler(event.server, false)
})

PlayerEvents.loggedIn(event => {
  let etat = mugsmpContratLire()
  if (mugsmpContratPayer(event.player, etat)) mugsmpContratEcrire(etat)
  if (mugsmpComNouveau(event.player)) return
  if (etat.fini) mugsmpContratZone(etat).forEach(ligne => event.player.tell('§6[Contrat]§r ' + ligne))
  // Une seule ligne à la connexion, le détail est dans /contrat.
  if (etat.objet && !etat.fini) event.player.tell(mugsmpContratLignes(etat)[0] + ' §e/contrat')
})

// Mort pendant la paye : il est payé en réapparaissant.
PlayerEvents.respawned(event => {
  let etat = mugsmpContratLire()
  if (mugsmpContratPayer(event.player, etat)) mugsmpContratEcrire(etat)
})

// /contrat, /contrat donner, et /contrat suivant pour les administrateurs.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(
    Commands.literal('contrat')
      .executes(contexte => {
        mugsmpContratLignes(mugsmpContratLire()).forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
        return 1
      })
      .then(
        Commands.literal('donner').executes(contexte => {
          let joueur = contexte.source.getPlayer()
          return joueur ? mugsmpContratDonner(joueur) : 0
        })
      )
      .then(
        Commands.literal('suivant')
          .requires(source => source.hasPermission(2))
          .executes(contexte => {
            mugsmpContratRenouveler(contexte.source.server, true)
            return 1
          })
      )
  )
})
