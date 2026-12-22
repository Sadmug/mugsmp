// MugSMP - pages d'indices vers les mods secrets.
//
// Des pages arrachées se trouvent dans des coffres ordinaires. Elles ne nomment
// jamais le mod : elles disent seulement où chercher. Les textes sont à vous,
// changez-les ici (utiliser l'apostrophe ’ et pas de guillemet droit).
// L'emplacement des lots est dans secrets.js.

const MUGSMP_INDICES_CHANCE = 0.04

const MUGSMP_INDICES = [
  {
    // Mahou Tsukai : Ancient City
    tables: ['minecraft:chests/abandoned_mineshaft', 'minecraft:chests/stronghold_library'],
    pages: [
      ['Page arrachée, tachée d’encre', 'Sous la ville qui écoute,', 'quelqu’un broyait des poudres.', 'Marche doucement.'],
      ['Page arrachée, à moitié brûlée', 'Le mortier est resté en bas,', 'là où il n’y a plus de lumière', 'et où le sol a des oreilles.']
    ]
  },
  {
    // Dimensional Doors : manoir des bois
    tables: ['minecraft:chests/pillager_outpost', 'minecraft:chests/shipwreck_map'],
    pages: [
      ['Page arrachée, pliée en quatre', 'Le manoir a plus de portes', 'que de pièces.', 'J’ai compté deux fois.'],
      ['Page arrachée, écriture tremblante', 'Au fond de la forêt sombre,', 'ils gardent de quoi signer', 'une déchirure dans l’air.']
    ]
  },
  {
    // Goety : sur les sorciers du mod
    tables: ['minecraft:chests/simple_dungeon', 'minecraft:chests/desert_pyramid'],
    pages: [
      ['Page arrachée, qui sent le soufre', 'Tous les sorciers ne sont pas', 'des sorcières.', 'Certains portent leur atelier sur eux.'],
      ['Page arrachée, couverte de cire', 'Il transformait la pierre', 'avec un simple infuseur.', 'Il ne le lâchera pas vivant.']
    ]
  }
]

function mugsmpIndicePage(page) {
  let texte = (ligne, couleur) => '\'{"text":"' + ligne + '","color":"' + couleur + '","italic":true}\''
  let lignes = page.slice(1).map(ligne => texte(ligne, 'gray')).join(',')
  return Item.of('minecraft:paper[custom_name=' + texte(page[0], 'gold') + ',lore=[' + lignes + ']]')
}

LootJS.modifiers(event => {
  MUGSMP_INDICES.forEach(indice => {
    indice.tables.forEach(table => {
      indice.pages.forEach(page => {
        event.addTableModifier(table).randomChance(MUGSMP_INDICES_CHANCE / indice.pages.length).addLoot(mugsmpIndicePage(page))
      })
    })
  })
})
