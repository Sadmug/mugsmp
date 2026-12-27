// MugSMP - messages de mort.
//
// Les phrases sont à vous : ajoutez, changez, enlevez. {j} est le joueur mort,
// {t} celui qui l'a tué. Une phrase est tirée au hasard selon la cause.
// Le message d'origine du jeu est coupé au démarrage (règle showDeathMessages).

const MUGSMP_MORTS = {
  joueur: ['{t} a envoyé {j} au cimetière, sans rancune', '{j} a voulu tester {t}, mauvaise idée', '{t} a plié {j} en deux'],
  creature: ['{j} s\'est fait plier par {t}', '{t} a trouvé {j} à son goût', '{j} contre {t}, le combat a pas duré longtemps'],
  fleche: ['{j} a pris une flèche de {t}, en plein dans la tête', '{t} a sniper {j} tranquille'],
  chute: ['{j} a oublié que le sol existait', '{j} s\'est pris pour un oiseau', '{j} a raté la marche, une grosse marche'],
  lave: ['{j} a pris un bain un peu trop chaud', '{j} a voulu nager dans la lave, sah quel plaisir', 'la lave a gagné contre {j}'],
  feu: ['{j} a fini bien cuit', '{j} a joué avec le feu', 'barbecue de {j}, venez c\'est gratuit'],
  noyade: ['{j} a oublié de respirer', '{j} s\'est pris pour un poisson', '{j} boit la tasse'],
  explosion: ['{j} a fait boum', '{j} est maintenant en plusieurs morceaux', 'on a retrouvé une chaussure de {j}'],
  vide: ['{j} est tombé dans le vide, au revoir', '{j} cherche encore le fond'],
  faim: ['{j} est mort de faim, y avait des ragoûts au spawn pourtant', '{j} a sauté un repas de trop'],
  mur: ['{j} s\'est coincé dans un mur, on sait pas comment', '{j} a pris un mur en pleine face'],
  plante: ['{j} a fait un câlin à un cactus', '{j} s\'est battu avec une plante et a perdu'],
  froid: ['{j} est congelé', '{j} avait pas mis de manteau'],
  foudre: ['{j} a pris la foudre, la malchance', 'le ciel aime pas {j}'],
  ecrase: ['{j} a pris un truc lourd sur la tête', '{j} est tout plat maintenant'],
  magie: ['{j} a pris un sort de travers', 'la magie c\'est pas pour {j}'],
  autre: ['{j} est mort, personne sait comment', '{j} a trouvé une nouvelle façon de mourir', 'repose en paix {j}, enfin jusqu\'au respawn']
}

// Causes du jeu rangées par famille.
const MUGSMP_MORTS_CAUSES = {
  fall: 'chute', stalagmite: 'chute',
  lava: 'lave', hotFloor: 'lave',
  inFire: 'feu', onFire: 'feu', campfire: 'feu', fireball: 'feu', unattributedFireball: 'feu',
  drown: 'noyade', dryout: 'noyade',
  explosion: 'explosion', 'explosion.player': 'explosion', fireworks: 'explosion', badRespawnPoint: 'explosion',
  outOfWorld: 'vide', starve: 'faim',
  inWall: 'mur', cramming: 'mur', flyIntoWall: 'mur',
  cactus: 'plante', sweetBerryBush: 'plante',
  freeze: 'froid', lightningBolt: 'foudre',
  anvil: 'ecrase', fallingBlock: 'ecrase', fallingStalactite: 'ecrase',
  magic: 'magie', indirectMagic: 'magie', wither: 'magie', dragonBreath: 'magie'
}

// Ceux qui viennent de mourir, pour leur proposer /back à la réapparition.
let mugsmpMortsRetour = {}

ServerEvents.loaded(event => {
  event.server.runCommandSilent('gamerule showDeathMessages false')
  // La nuit passe dès qu'un tiers des joueurs dort.
  event.server.runCommandSilent('gamerule playersSleepingPercentage 33')
})

EntityEvents.death(event => {
  if (!event.entity.isPlayer()) return
  let nom = String(event.entity.username)
  mugsmpMortsRetour[nom] = true
  let cause = event.source ? String(event.source.getType()) : ''
  let auteur = event.source ? event.source.getActual() : null
  if (auteur && auteur.isPlayer() && String(auteur.username) === nom) auteur = null
  let famille = MUGSMP_MORTS_CAUSES[cause] || 'autre'
  // Un tueur passe avant la cause, sauf s'il ne reste rien à ramasser.
  if (auteur && famille !== 'explosion') famille = auteur.isPlayer() ? 'joueur' : cause === 'arrow' ? 'fleche' : 'creature'
  let phrases = MUGSMP_MORTS[famille]
  let tueur = auteur ? String(auteur.getName().getString()) : ''
  let phrase = phrases[Math.floor(Math.random() * phrases.length)].replace('{j}', nom).replace('{t}', tueur)
  event.server.tell('§7' + phrase)
  mugsmpJournalAjouter('morts', nom, 1)
  if (!auteur) mugsmpJournalNoter('betises', phrase)
})

// /back est réglé dans config/ftbessentials.snbt : une fois par mort.
PlayerEvents.respawned(event => {
  let nom = String(event.player.username)
  if (!mugsmpMortsRetour[nom]) return
  delete mugsmpMortsRetour[nom]
  event.player.tell(Text.of('§eClique ici§r ou tape §e/back§r pour retourner où tu es mort. Ta tombe garde tes affaires.').clickRunCommand('/back'))
})
