// Blocs des réseaux AE2 qui ne se déplacent pas.
//  - Emballés dans une boîte en carton de Mekanism pendant une fabrication, ils dupliquent
//    ce qu'ils contiennent. Ni AE2 ni Mekanism ne comptent le corriger.
//  - Embarqués sur un véhicule de Create Aeronautics, ils font planter le serveur à la
//    sauvegarde du monde.
// L'étiquette commune arrête la boîte en carton, Carry On et les engins de Create.
// Celle d'Aeronautics laisse le bloc au sol à l'assemblage du véhicule.
// La pierre céleste et le quartz décoratifs restent libres.
const MUGSMP_AE2_FIXES = {
  ae2: ['1k_crafting_storage', '4k_crafting_storage', '16k_crafting_storage', '64k_crafting_storage',
    '256k_crafting_storage', 'cable_bus', 'charger', 'chest', 'controller', 'crafting_accelerator',
    'crafting_monitor', 'crafting_unit', 'creative_energy_cell', 'crystal_resonance_generator',
    'dense_energy_cell', 'drive', 'energy_acceptor', 'energy_cell', 'growth_accelerator', 'inscriber',
    'interface', 'io_port', 'molecular_assembler', 'pattern_provider', 'quantum_link', 'quantum_ring',
    'spatial_anchor', 'spatial_io_port', 'spatial_pylon', 'vibration_chamber', 'wireless_access_point'],
  extendedae: ['assembler_matrix_crafter', 'assembler_matrix_frame', 'assembler_matrix_glass',
    'assembler_matrix_pattern', 'assembler_matrix_speed', 'assembler_matrix_wall', 'caner', 'circuit_cutter',
    'crystal_assembler', 'crystal_fixer', 'ex_charger', 'ex_drive', 'ex_inscriber', 'ex_interface', 'ex_io_port',
    'ex_molecular_assembler', 'ex_pattern_provider', 'ingredient_buffer', 'oversize_interface',
    'wireless_connect', 'wireless_hub'],
  extendedae_plus: ['4x_crafting_accelerator', '16x_crafting_accelerator', '64x_crafting_accelerator',
    '256x_crafting_accelerator', '1024x_crafting_accelerator', 'assembler_matrix_crafter_plus',
    'assembler_matrix_hybrid_plus', 'assembler_matrix_pattern_plus', 'assembler_matrix_speed_plus',
    'assembler_matrix_upload_core', 'circuit_cutter_plus', 'crystal_assembler_plus',
    'labeled_wireless_transceiver', 'mirror_pattern_provider', 'network_pattern_controller',
    'super_assembler_matrix_frame', 'super_assembler_matrix_wall', 'tag_inventory_me_interface',
    'wireless_transceiver'],
  megacells: ['1m_crafting_storage', '4m_crafting_storage', '16m_crafting_storage', '64m_crafting_storage',
    '256m_crafting_storage', 'mega_crafting_accelerator', 'mega_crafting_monitor', 'mega_crafting_unit',
    'mega_energy_cell', 'mega_interface', 'mega_pattern_provider'],
  advanced_ae: ['adv_pattern_provider', 'small_adv_pattern_provider', 'data_entangler', 'quantum_accelerator',
    'quantum_core', 'quantum_crafter', 'quantum_multi_threader', 'quantum_storage_128', 'quantum_storage_256',
    'quantum_structure', 'quantum_unit', 'reaction_chamber'],
  appflux: ['flux_accessor'],
  appliedcreate: ['andesite_pattern_provider', 'brass_pattern_provider', 'kinetic_energy_acceptor',
    'me_blueprint_cannon', 'me_gearbox', 'spatial_assembler'],
  appliedcooking: ['kitchen_station'],
  applieddelight: ['me_cooking_pot'],
  createappliedkinetics: ['energy_provider', 'me_proxy'],
  createstockbridge: ['ae_bridge'],
  merequester: ['requester'],
  appbot: ['fluix_mana_pool']
}

const MUGSMP_PLAN_INTERDIT = [
  'numismatics:vendor', 'numismatics:creative_vendor', 'numismatics:brass_depositor',
  'numismatics:andesite_depositor', 'numismatics:blaze_banker', 'numismatics:bank_terminal',
  'numismatics:salepoint', 'mekanism:personal_chest', 'mekanism:personal_barrel'
]

// Tous les blocs qui se joignent pour ne faire qu'un seul réservoir ou un seul coffre
const MUGSMP_CARTON_INTERDIT = /^(create:(creative_fluid_tank|fluid_tank|item_vault)|create_connected:(creative_fluid_vessel|fluid_vessel|item_silo)|create_dragons_plus:.*fluid_tank|create_vibrant_vaults:.+|createcasing:.+_fluid_tank|tfmg:.+_(tank|tower|stove|oven|furnace).*|tfmg:(coke_oven|blast_.+|.*distill.*)|createaddition:modular_accumulator|tfmg:firebox|numismatics:.+)$/

// Un tuyau à objets de Mekanism faisait tomber ce qu'il transportait en double au départ et au
// démontage d'un véhicule, et un rotor de turbine ses pales
const MUGSMP_MEKANISM_DOUBLES = /^(mekanism:.*(logistical|restrictive|diversion)_transporter|mekanismgenerators:turbine_rotor)$/

const MUGSMP_MINEUR_INTERDIT = [
  '#c:chests', '#c:barrels', '#minecraft:shulker_boxes', '#c:relocation_not_supported',
  'mekanism:personal_chest', 'mekanism:personal_barrel', 'mekanism:qio_drive_array', 'minecraft:spawner'
]

ServerEvents.tags('block', event => {
  Object.keys(MUGSMP_AE2_FIXES).forEach(mod => {
    MUGSMP_AE2_FIXES[mod].forEach(bloc => {
      event.add('c:relocation_not_supported', mod + ':' + bloc)
      event.add('simulated:non_movable', mod + ':' + bloc)
      // Posé à la main sur un véhicule déjà assemblé, il se dupliquait au démontage
      event.add('sable:silent_assembly_removal', mod + ':' + bloc)
    })
  })

  event.add('sable:silent_assembly_removal', MUGSMP_MEKANISM_DOUBLES)

  // Un générateur ne s'emballe pas : Carry On et le toucher de soie ont leurs propres règles
  event.add('mekanism:cardboard_blacklist', 'minecraft:spawner')
  // Une citerne ou un coffre de plusieurs blocs, emballé par un seul de ses blocs, se
  // dupliquait avec son contenu. Les boutiques ne se volent pas en un clic.
  event.add('mekanism:cardboard_blacklist', MUGSMP_CARTON_INTERDIT)

  // Le mineur numérique traverse les murs : il ne prend ni coffres ni réseaux
  MUGSMP_MINEUR_INTERDIT.forEach(bloc => event.add('mekanism:miner_blacklist', bloc))

  // Le plan d'annihilation d'AE2 casse sans demander à la boutique ni au coffre s'il a le droit
  MUGSMP_PLAN_INTERDIT.forEach(bloc => event.add('ae2:blacklisted/annihilation_plane', bloc))
})
