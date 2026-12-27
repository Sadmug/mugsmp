// Correctifs de recettes et d'etiquettes issus du bilan MugSMP S3.

ServerEvents.recipes(event => {
  // Table murale d'Interiors (ancien dossier recipes/ ignore en 1.21.1)
  event.shaped('4x interiors:wall_mounted_table', ['#X#'], {
    '#': '#minecraft:planks',
    X: '#minecraft:wooden_slabs'
  })

  // Faille netherite infinie au palier 4
  event.remove({ id: 'eternal_starlight:alloy/netherite' })

  // Faille or infini via dalles Garnished au tailleur de pierre
  event.remove({ id: 'garnished:crushing/zultanite/gold_from_zultanite' })
  event.remove({ id: 'garnished:crushing/materials_from_unstable_stone' })

  // Charme du vent : il lit le clavier du joueur, ce qu'un serveur ne peut pas faire.
  // Notre correctif l'empêche de planter le serveur, mais il ne sert à rien.
  event.remove({ output: 'charms:wind_charm' })

  // Tinkers' Construct : un villageois soigné en boucle dans la fonderie donnait des émeraudes sans fin
  event.remove({ id: 'modernfoundry:smeltery/entity_melting/villager' })

  // Armure Excelsius (vol permanent) et la tenue d'ingénieur dont elle part : bloquées.
  // Elles sont aussi masquées dans JEI (client_scripts/mugsmp/blocages.js).
  event.remove({ output: /^cataclysm_spellbooks:(excelsius_.+|engineer_(hood|suit|leggings|boots))$/ })
})

ServerEvents.tags('item', event => {
  // Argent brut de Silent's Gems dans le tag commun pour le broyage
  event.add('c:raw_materials/silver', 'silentgems:raw_silver')

  // Teinture des chaises d'Interiors (etiquettes c:<couleur>_dyes vides)
  const couleurs = [
    'white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray',
    'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black'
  ]
  couleurs.forEach(c => event.add('c:' + c + '_dyes', '#c:dyes/' + c))
})

ServerEvents.tags('entity_type', event => {
  // Repare l'enchantement Empalement casse par une reference inexistante de Species
  event.remove('minecraft:aquatic', 'species:tide_monk')
  event.remove('minecraft:not_scary_for_pufferfish', 'species:tide_monk')
})
