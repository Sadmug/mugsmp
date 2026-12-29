// MugSMP - la chasse aux géants, après le dragon.
//
// Sept boss à battre ensemble une fois le palier 4 ouvert. À la première
// victoire sur chacun, tous les joueurs proches sont payés. Quand les sept sont
// tombés, tous ceux qui ont participé à au moins une chasse touchent le gros lot.
// Un géant battu avant le palier 4 compte aussi.

const MUGSMP_GEANTS_ETAT = 'kubejs/config/mugsmp-geants.json'
const MUGSMP_GEANTS_PALIER = 4
const MUGSMP_GEANTS_PAYE = 2000
const MUGSMP_GEANTS_FINAL = 8000

const MUGSMP_GEANTS = {
  'cataclysm:maledictus': { nom: 'Maledictus', piste: 'une prison gelée, dans les plaines enneigées.' },
  'cataclysm:scylla': { nom: 'Scylla', piste: 'une acropole, dans les océans chauds.' },
  'cataclysm:ender_guardian': { nom: 'Ender Guardian', piste: 'une citadelle en ruine, sur les îles de l\'End.' },
  'bosses_of_mass_destruction:obsidilith': { nom: 'Obsidilith', piste: 'une arène, sur les îles de l\'End.' },
  'legendary_monsters:annihilation_pursuer': { nom: 'Annihilation Pursuer', piste: 'une station spatiale, sur les îles de l\'End.' },
  'aether:sun_spirit': { nom: 'Sun Spirit', piste: 'le donjon d\'or de l\'Aether.' },
  'eternal_starlight:lunar_monstrosity': { nom: 'Lunar Monstrosity', piste: 'le jardin maudit, dans Eternal Starlight.' }
}

function mugsmpGeantsLire() {
  return mugsmpComLire(MUGSMP_GEANTS_ETAT, { vaincus: {}, fini: false })
}

function mugsmpGeantsLignes() {
  let ids = Object.keys(MUGSMP_GEANTS)
  if (mugsmpComPalier() < MUGSMP_GEANTS_PALIER) return ['§5[Géants]§r La chasse ouvre après l\'Ender Dragon, au palier ' + MUGSMP_GEANTS_PALIER + '.']
  let vaincus = mugsmpGeantsLire().vaincus
  let lignes = ['§5[Géants]§r Tombés : ' + ids.filter(id => vaincus[id]).length + ' sur ' + ids.length + '. ' + MUGSMP_GEANTS_PAYE + ' dinars par chasseur, et ' + MUGSMP_GEANTS_FINAL + ' à la fin.']
  ids.forEach(id => {
    let geant = MUGSMP_GEANTS[id]
    lignes.push(vaincus[id] ? '§a' + geant.nom + '§r : battu par ' + vaincus[id].join(', ') : '§e' + geant.nom + '§r : ' + geant.piste)
  })
  return lignes
}

EntityEvents.death(event => {
  let id = String(event.entity.type)
  let geant = MUGSMP_GEANTS[id]
  if (!geant) return
  if (event.source && String(event.source.getType()) === 'mekanism.laser') return
  let etat = mugsmpGeantsLire()
  if (etat.vaincus[id]) return
  let chasseurs = mugsmpBossPresents(event.entity, event.server).map(joueur => String(joueur.username))
  if (chasseurs.length === 0) return
  let serveur = event.server
  let ids = Object.keys(MUGSMP_GEANTS)
  etat.vaincus[id] = chasseurs
  let nombre = ids.filter(cle => etat.vaincus[cle]).length
  let gagne = nombre === ids.length && !etat.fini
  if (gagne) etat.fini = true
  mugsmpComEcrire(MUGSMP_GEANTS_ETAT, etat)
  chasseurs.forEach(nom => mugsmpComVerserNom(serveur, nom, MUGSMP_GEANTS_PAYE))
  serveur.tell('§5[Géants]§r ' + geant.nom + ' est tombé ! ' + nombre + ' sur ' + ids.length + '. ' + MUGSMP_GEANTS_PAYE + ' dinars pour ' + chasseurs.join(', ') + '.')
  mugsmpJournalNoter('geants', geant.nom + ' (' + chasseurs.join(', ') + ')')
  serveur.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 0.7 1')
  if (!gagne) return
  let tous = []
  ids.forEach(cle => etat.vaincus[cle].forEach(nom => { if (tous.indexOf(nom) < 0) tous.push(nom) }))
  tous.forEach(nom => mugsmpComVerserNom(serveur, nom, MUGSMP_GEANTS_FINAL))
  serveur.tell('§5[Géants]§r Tous les géants sont tombés ! ' + MUGSMP_GEANTS_FINAL + ' dinars de plus pour ' + tous.join(', ') + '.')
  mugsmpJournalNoter('geants', 'la chasse est finie, respect')
})

ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(
    Commands.literal('geants').executes(contexte => {
      mugsmpGeantsLignes().forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
      return 1
    })
  )
})
