// MugSMP - l'Explorer's Compass coûte très cher.
//
// 36 diamants, 36 émeraudes et une boussole de récupération (8 éclats d'écho,
// qui se trouvent dans les cités antiques). Tout existe dès le palier 1.
ServerEvents.recipes(event => {
  event.remove({ output: 'explorerscompass:explorerscompass' })
  event.shaped('explorerscompass:explorerscompass', ['DED', 'ERE', 'DED'], {
    D: 'minecraft:diamond_block',
    E: 'minecraft:emerald_block',
    R: 'minecraft:recovery_compass'
  }).id('mugsmp:explorers_compass')
})
