// Correctifs de recettes et d'etiquettes issus du bilan MugSMP S3.

ServerEvents.recipes(event => {
  // Table murale d'Interiors (ancien dossier recipes/ ignore en 1.21.1)
  event.shaped('4x interiors:wall_mounted_table', ['#X#'], {
    '#': '#minecraft:planks',
    X: '#minecraft:wooden_slabs'
  })

  // Faille netherite infinie au palier 4
  event.remove({ id: 'eternal_starlight:alloy/netherite' })

  // Charme du vent : il lit le clavier du joueur, ce qu'un serveur ne peut pas faire.
  // Notre correctif l'empêche de planter le serveur, mais il ne sert à rien.
  event.remove({ output: 'charms:wind_charm' })

  // Tinkers' Construct : un villageois soigné en boucle dans la fonderie donnait des émeraudes sans fin
  event.remove({ id: 'modernfoundry:smeltery/entity_melting/villager' })

  // Mekanism : l'acier vient de TFMG, et chaque circuit passe par une pièce de Create ou
  // de TFMG. Ces recettes-ci s'en passaient. Les autres recettes reliées sont dans
  // kubejs/data/mekanism, mekanismgenerators et ae2.
  event.remove([
    { id: 'mekanism:processing/steel/enriched_iron_to_dust' },
    { id: 'mekanism:control_circuit/infused_advanced' },
    { id: 'mekanism:control_circuit/infused_elite' },
    { id: 'mekanism:control_circuit/infused_ultimate' }
  ])

  // Mekanism : le combineur refait un minerai avec cinq poussières, et le broyeur d'Occultism
  // en rend six ou neuf. Diamants, émeraudes et fluorite sans fin.
  event.remove({ id: /^mekanism:processing\/(diamond|emerald|fluorite)\/to_(deepslate_)?ore$/ })

  // Chargement permanent de zones : seulement par FTB Chunks, neuf par équipe (REGLES.md).
  // Ces trois objets sont aussi masqués dans JEI (client_scripts/mugsmp/blocages.js).
  event.remove([
    { output: 'ae2:spatial_anchor' },
    { output: 'mekanism:upgrade_anchor' },
    { output: 'mekanism:dimensional_stabilizer' }
  ])

  // Canon à matière d'AE2 : une pépite d'or faisait 50 dégâts à 255 blocs. Il ne tire plus
  // que des billes de matière (kubejs/data/ae2/recipe/matter_cannon/matter_ball.json).
  event.remove({ id: /^ae2:matter_cannon\/nuggets\// })

  // ExtendedAE Plus : ces recettes rendaient le composant et perdaient l'accélérateur
  event.remove({ id: /^extendedae_plus:.+_core_recovery$/ })

  // Occultism : son broyeur changeait un amas de Mekanism en six poussières au lieu d'une,
  // soit dix-huit lingots par minerai
  event.remove({ id: /^occultism:crushing\/.+_dirty_dust_from_clump$/ })

  // Boucles qui créaient de la matière, trouvées en cherchant celles de Mekanism :
  //  - un lingot d'acier taillé en quatre fers à béton en refondait deux
  //  - une chaîne pressée avec six pépites de fer en refondait onze
  //  - le plastron et la jambière de l'esprit du vent rendaient plus de diamants qu'ils n'en coûtent
  //  - une planche découpée en trappe ou en porte par Create en rendait trois à la scierie
  event.remove([
    { id: 'modernfoundry:smeltery/melting/metal/steel/rod' },
    { id: 'modernfoundry:smeltery/melting/metal/iron/chain' },
    { id: /^modulargolems:crushing\/wind_spirit_(chestplate|shinguard)$/ },
    { id: /^mekanism:sawing\/((trapdoor|door|fence_gate)\/|stairs$|slabs$)/ },
    { id: /^deeperdarker:compatibility\/mekanism\/sawing\/(trapdoor|door|fence_gate)\// },
    // Bois vivant et bois rêvé recollés, perles de l'End recristallisées
    // et dalles retaillées en blocs entiers
    { id: /^botania:slab_recombine\/(livingwood|dreamwood)$/ },
    { id: 'occultism:crystallize/ender_pearl' },
    { type: 'minecraft:stonecutting', id: /^minecraft:.+_from_.+_slab_stonecutting$/ }
  ])

  // Mekanism TFMG Compat : neuf plaques lourdes ou neuf feuilles de plomb sorties d'un bloc à
  // la main, et des plaques renforcées de Create sans lave ni presse
  event.remove([
    { id: /^mekanism:processing\/(steel|lead)\/ingot\/from_block$/ },
    { id: 'mekanism:storage_blocks/steel' },
    { id: 'mekanism:processing/lead/storage_blocks/from_ingots' },
    { id: 'mekanism_tfmg_compat:sturdy_sheet' }
  ])

  // Applied Create : une cellule créative se changeait en moteur créatif, et l'inverse
  event.remove({ id: /^appliedcreate:creative_/ })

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

// Ce bloc se fabrique avec quatre redstones et comptait comme un minerai : il en rendait douze
ServerEvents.tags('item', event => {
  event.remove('minecraft:redstone_ores', 'regions_unexplored:raw_redstone_block')
  event.remove('c:ores/redstone', 'regions_unexplored:raw_redstone_block')
})

// L'accélérateur de croissance d'AE2 poussait aussi les cultures, 136 fois plus vite.
// Il garde ce pour quoi il est fait : les cristaux.
ServerEvents.tags('block', event => {
  event.removeAll('ae2:growth_acceleratable')
  event.add('ae2:growth_acceleratable', '#c:budding_blocks')
  event.add('ae2:growth_acceleratable', /^(extendedae:entro|extendedae_plus:lattra)_budding_.+$/)
})

ServerEvents.tags('entity_type', event => {
  // Repare l'enchantement Empalement casse par une reference inexistante de Species
  event.remove('minecraft:aquatic', 'species:tide_monk')
  event.remove('minecraft:not_scary_for_pufferfish', 'species:tide_monk')
})
