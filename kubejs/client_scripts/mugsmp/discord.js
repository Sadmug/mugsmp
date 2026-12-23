// MugSMP - ce que Discord affiche sous le pseudo du joueur (mod SDRP).
// Le nom du jeu et les images viennent de l'application Discord, voir
// tools/discord/LISEZMOI.md. Ici on choisit la phrase : le palier du serveur
// et l'endroit où se trouve le joueur.

// Une dimension absente de cette liste s'affiche « En vadrouille ». Celles des
// mods secrets n'y sont pas, exprès : Discord les révélerait à tout le monde.
const MUGSMP_DISCORD_LIEUX = {
  'minecraft:overworld': 'En surface',
  'minecraft:the_nether': 'Dans le Nether',
  'minecraft:the_end': 'Dans l’End',
  'twilightforest:twilight_forest': 'Dans la Twilight Forest',
  'the_bumblezone:the_bumblezone': 'Chez les abeilles',
  'undergarden:undergarden': 'Dans l’Undergarden',
  'deeperdarker:otherside': 'Dans l’Otherside',
  'aether:the_aether': 'Dans l’Aether',
  'eternal_starlight:starlight': 'Dans Eternal Starlight'
}

let mugsmpDiscordPalier = 1
let mugsmpDiscordDernier = ''

function mugsmpDiscordLieu(dimension) {
  let lieu = 'En vadrouille'
  Object.keys(MUGSMP_DISCORD_LIEUX).forEach(cle => {
    if (dimension === cle || dimension.endsWith(' ' + cle + ']')) lieu = MUGSMP_DISCORD_LIEUX[cle]
  })
  return lieu
}

// Envoyé par le serveur à la connexion et à l'ouverture d'un palier.
NetworkEvents.dataReceived('mugsmp_palier', event => {
  mugsmpDiscordPalier = Number(event.data.getInt('palier')) || 1
})

// Toutes les cinq secondes, et seulement si la phrase a changé.
ClientEvents.tick(event => {
  let joueur = event.player
  if (!joueur || joueur.tickCount % 100 !== 0) return
  let phrase = 'Palier ' + mugsmpDiscordPalier + ' · ' + mugsmpDiscordLieu(String(joueur.level.dimension))
  if (phrase === mugsmpDiscordDernier) return
  mugsmpDiscordDernier = phrase
  SDRP.setState(phrase, 'Palier ' + mugsmpDiscordPalier, 'palier_' + mugsmpDiscordPalier)
})

ClientEvents.loggedOut(event => {
  mugsmpDiscordDernier = ''
})
