// MugSMP - armes uniques.
//
// Chaque arme unique de Simply Swords n'existe qu'en un seul exemplaire sur le
// serveur. Elles ne se trouvent plus dans les coffres ni sur les créatures :
// seul un boss peut en lâcher une, avec une faible chance, et une arme déjà
// sortie ne retombera jamais. L'arme au sol ne disparaît pas avec le temps et
// ne craint ni le feu, ni la lave, ni les explosions.
//
// La liste des armes déjà sorties est gardée dans kubejs/config/mugsmp-uniques.json.

const MUGSMP_UNIQUES_ETAT = 'kubejs/config/mugsmp-uniques.json'

// Chance qu'un boss lâche une arme unique à chaque victoire.
const MUGSMP_UNIQUES_CHANCE = 0.1

// Boss qui peuvent lâcher une arme unique.
const MUGSMP_UNIQUES_BOSS = {
  'mowziesmobs:ferrous_wroughtnaut': 'Ferrous Wroughtnaut',
  'mowziesmobs:frostmaw': 'Frostmaw',
  'cataclysm:ignis': 'Ignis',
  'cataclysm:netherite_monstrosity': 'Netherite Monstrosity',
  'minecraft:wither': 'Wither',
  'minecraft:elder_guardian': 'Elder Guardian',
  'illagerinvasion:invoker': 'Invoker',
  'bosses_of_mass_destruction:lich': 'Night Lich',
  'bosses_of_mass_destruction:void_blossom': 'Void Blossom',
  'bosses_of_mass_destruction:gauntlet': 'Nether Gauntlet',
  'twilightforest:hydra': 'Hydra',
  'irons_spellbooks:dead_king': 'The Dead King',
  'cataclysm:the_leviathan': 'The Leviathan',
  'cataclysm:ancient_remnant': 'Ancient Remnant',
  'cataclysm:the_harbinger': 'The Harbinger',
  'undergarden:forgotten_guardian': 'Forgotten Guardian',
  'minecraft:ender_dragon': 'Ender Dragon',
}

// Armes uniques mises en jeu (celles que le mod distribuait en butin).
const MUGSMP_UNIQUES = [
  'simplyswords:watcher_claymore',
  'simplyswords:brimstone_claymore',
  'simplyswords:storms_edge',
  'simplyswords:stormscale',
  'simplyswords:stormbringer',
  'simplyswords:bramblethorn',
  'simplyswords:watching_warglaive',
  'simplyswords:toxic_longsword',
  'simplyswords:emberblade',
  'simplyswords:frostfall',
  'simplyswords:soulpyre',
  'simplyswords:molten_edge',
  'simplyswords:livyatan',
  'simplyswords:icewhisper',
  'simplyswords:arcanethyst',
  'simplyswords:thunderbrand',
  'simplyswords:hearthflame',
  'simplyswords:twisted_blade',
  'simplyswords:soulrender',
  'simplyswords:soulkeeper',
  'simplyswords:soulstealer',
  'simplyswords:mjolnir',
  'simplyswords:slumbering_lichblade',
  'simplyswords:shadowsting',
  'simplyswords:dormant_relic',
  'simplyswords:whisperwind',
  'simplyswords:emberlash',
  'simplyswords:waxweaver',
  'simplyswords:hiveheart',
  'simplyswords:stars_edge',
  'simplyswords:wickpiercer',
  'simplyswords:tempest',
  'simplyswords:flamewind',
  'simplyswords:ribboncleaver',
  'simplyswords:riftmane',
  'simplyswords:dawnquiver',
  'simplyswords:caelestis',
  'simplyswords:wraithfang',
  'simplyswords:bloodwake',
  'simplyswords:chompolotl',
]

function mugsmpUniquesSorties() {
  let lu = mugsmpComOuvrir(MUGSMP_UNIQUES_ETAT)
  let sorties = {}
  if (lu && lu.sorties) {
    MUGSMP_UNIQUES.forEach(id => {
      if (lu.sorties[id]) sorties[id] = String(lu.sorties[id])
    })
  }
  return sorties
}

function mugsmpNomUnique(id) {
  return id.split(':')[1].split('_').map(mot => mot.charAt(0).toUpperCase() + mot.slice(1)).join(' ')
}

// Plus aucune arme unique dans les coffres, sur les créatures ou à la pêche.
LootJS.modifiers(event => {
  event.addTableModifier(/.*/).removeLoot('#simplyswords:uniques')
})

EntityEvents.death(event => {
  let boss = MUGSMP_UNIQUES_BOSS[String(event.entity.type)]
  if (!boss) return
  // Un laser de Mekanism tue un boss tout seul : pas d'arme unique à la chaîne
  if (event.source && String(event.source.getType()) === 'mekanism.laser') return
  if (Math.random() >= MUGSMP_UNIQUES_CHANCE) return
  let sorties = mugsmpUniquesSorties()
  let restantes = MUGSMP_UNIQUES.filter(id => !sorties[id])
  if (restantes.length === 0) return
  let arme = restantes[Math.floor(Math.random() * restantes.length)]
  sorties[arme] = boss
  mugsmpComGarder(MUGSMP_UNIQUES_ETAT, { sorties: sorties })
  let objet = event.level.createEntity('minecraft:item')
  objet.item = Item.of(arme)
  objet.setPosition(event.entity.x, event.entity.y + 0.5, event.entity.z)
  objet.mergeNbt({ Invulnerable: true, Age: -32768, PickupDelay: 40, Glowing: true })
  objet.spawn()
  let total = MUGSMP_UNIQUES.length
  event.server.tell('[MugSMP] ' + boss + ' a lâché une arme unique : ' + mugsmpNomUnique(arme) + ' (' + (total - restantes.length + 1) + ' sur ' + total + ').')
})

// Une arme unique jetée ou tombée d'un inventaire reste indestructible.
EntityEvents.spawned(event => {
  let entite = event.entity
  if (String(entite.type) !== 'minecraft:item') return
  if (!entite.item || MUGSMP_UNIQUES.indexOf(String(entite.item.id)) < 0) return
  entite.mergeNbt({ Invulnerable: true, Age: -32768 })
})

// /uniques : liste des armes uniques déjà sorties et de qui les a lâchées.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands
  event.register(Commands.literal('uniques').executes(contexte => {
    let sorties = mugsmpUniquesSorties()
    let ids = Object.keys(sorties)
    contexte.source.sendSystemMessage(Text.of('Armes uniques sorties : ' + ids.length + ' sur ' + MUGSMP_UNIQUES.length))
    ids.forEach(id => contexte.source.sendSystemMessage(Text.of('- ' + mugsmpNomUnique(id) + ' (' + sorties[id] + ')')))
    return 1
  }))
})
