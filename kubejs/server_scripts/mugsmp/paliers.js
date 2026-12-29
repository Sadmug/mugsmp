// MugSMP - paliers de la saison, communs à tout le serveur.
//
// Un palier s'ouvre pour tout le monde quand deux conditions sont réunies :
//   1. les boss requis ont été vaincus (par n'importe quel joueur),
//   2. un administrateur lance /palier ouvrir.
// Il n'y a pas de date imposée : c'est l'administrateur qui choisit le moment.
//
// Les seize yeux du portail de l'End (End Remastered) sont des objets uniques :
// chacun tombe une seule fois, à la première victoire sur son boss, et ne peut
// être ni fabriqué ni trouvé ailleurs. Le portail en demande douze.
//
// L'état du serveur (palier courant, boss vaincus) est écrit dans
// kubejs/config/mugsmp-etat.json. Ce fichier n'est pas livré avec le pack :
// il appartient au serveur et survit aux mises à jour.

const MUGSMP_ETAT = 'kubejs/config/mugsmp-etat.json'
const MUGSMP_PALIER_MAX = 4

// Boss suivis par le serveur. "oeil" : l'œil unique lâché à la première victoire.
const MUGSMP_SUIVIS = {
  'mowziesmobs:ferrous_wroughtnaut': { nom: 'Ferrous Wroughtnaut', oeil: 'endrem:lost_eye' },
  'mowziesmobs:frostmaw': { nom: 'Frostmaw', oeil: 'endrem:cold_eye' },
  'cataclysm:ignis': { nom: 'Ignis', oeil: 'endrem:nether_eye' },
  'cataclysm:netherite_monstrosity': { nom: 'Netherite Monstrosity', oeil: 'endrem:cursed_eye' },
  'minecraft:wither': { nom: 'Wither', oeil: 'endrem:wither_eye' },
  'minecraft:elder_guardian': { nom: 'Elder Guardian', oeil: 'endrem:guardian_eye' },
  'illagerinvasion:invoker': { nom: 'Invoker', oeil: 'endrem:magical_eye' },
  'bosses_of_mass_destruction:lich': { nom: 'Night Lich', oeil: 'endrem:undead_eye' },
  'bosses_of_mass_destruction:void_blossom': { nom: 'Void Blossom', oeil: 'endrem:exotic_eye' },
  'bosses_of_mass_destruction:gauntlet': { nom: 'Nether Gauntlet', oeil: 'endrem:corrupted_eye' },
  'twilightforest:hydra': { nom: 'Hydra', oeil: 'endrem:rogue_eye' },
  'irons_spellbooks:dead_king': { nom: 'The Dead King', oeil: 'endrem:evil_eye' },
  'cataclysm:the_leviathan': { nom: 'The Leviathan', oeil: 'endrem:black_eye' },
  'cataclysm:ancient_remnant': { nom: 'Ancient Remnant', oeil: 'endrem:old_eye' },
  'cataclysm:the_harbinger': { nom: 'The Harbinger', oeil: 'endrem:witch_eye' },
  'undergarden:forgotten_guardian': { nom: 'Forgotten Guardian', oeil: 'endrem:cryptic_eye' },
  'minecraft:ender_dragon': { nom: 'Ender Dragon', oeil: null }
}

// Boss à vaincre pour ouvrir chaque palier. "tous" : chacun est requis.
// "un" : un seul de la liste suffit.
const MUGSMP_BOSS = {
  2: { tous: ['mowziesmobs:ferrous_wroughtnaut', 'mowziesmobs:frostmaw'], un: [] },
  3: { tous: ['cataclysm:ignis', 'cataclysm:netherite_monstrosity'], un: [] },
  4: { tous: ['minecraft:ender_dragon'], un: [] }
}

// Palier à partir duquel chaque dimension est accessible.
// Une dimension absente de cette liste est toujours ouverte.
// L'End est ouvert dès le palier 3, mais son portail demande douze yeux.
const MUGSMP_DIMENSIONS = {
  'minecraft:the_nether': 2,
  'twilightforest:twilight_forest': 2,
  'the_bumblezone:the_bumblezone': 2,
  'undergarden:undergarden': 3,
  'deeperdarker:otherside': 3,
  'minecraft:the_end': 3,
  'aether:the_aether': 4,
  'eternal_starlight:starlight': 4
}

// Recettes retirées tant que le palier n'est pas ouvert. Chaque entrée est un
// filtre de recette KubeJS, par exemple { output: 'minecraft:diamond_pickaxe' }
// ou { id: 'create:crafting/kinetics/steam_engine' }.
const MUGSMP_RECETTES = {
  2: [
    // Table d'enchantement : le palier 1 s'arrête à la puissance 45
    { id: 'apothic_enchanting:infusion/infused_seashelf' },
    { id: 'apothic_enchanting:crystal_seashelf' },
    { id: 'apothic_enchanting:heart_seashelf' },
    { id: 'apothic_enchanting:infusion/infused_hellshelf' },
    { id: 'apothic_enchanting:blazing_hellshelf' },
    { id: 'apothic_enchanting:glowing_hellshelf' },
    // The Factory Must Grow : acier
    { output: 'tfmg:coke_oven' },
    { output: 'tfmg:blast_furnace_output' },
    { output: 'tfmg:blast_stove' },
    // Create Nuclear et Big Cannons : le même acier, sans four
    { id: 'createnuclear:mixing/steel' },
    { id: 'createbigcannons:mixing/alloy_steel' },
    // Create : le brûleur vide capture aussi un blaze sur un générateur de surface
    { output: 'create:empty_blaze_burner' },
    // Crafts & Additions : électricité
    { output: 'createaddition:alternator' },
    { output: 'createaddition:electric_motor' },
    { output: 'createaddition:tesla_coil' },
    { output: 'createaddition:modular_accumulator' },
    // Iron's Spells : amélioration des sorts
    { output: 'irons_spellbooks:arcane_anvil' },
    // Malum : runes
    { output: 'malum:runic_workbench' },
    { id: 'malum:spirit_infusion/runic_workbench' },
    // Occultism : craies dorée et violette
    { output: 'occultism:chalk_yellow_impure' },
    { output: 'occultism:chalk_gold' },
    { output: 'occultism:chalk_purple_impure' },
    { output: 'occultism:chalk_purple' },
    { id: 'occultism:spirit_fire/chalk_gold' },
    { id: 'occultism:spirit_fire/chalk_purple' },
    // Apotheosis : reforge et taille des gemmes
    { output: 'apotheosis:reforging_table' },
    { output: 'apotheosis:gem_cutting_table' },
    // Charms : la résistance et la force, portées en permanence
    { output: 'charms:resistance_charm' },
    { output: 'charms:strength_charm' },
    // Tinkers' Construct (identifiant modernfoundry) : le cobalt vient du Nether. Le laiton
    // de la fonderie se passerait du brûleur à blaze de Create.
    { id: 'modernfoundry:smeltery/alloys/molten_brass' },
    { id: 'modernfoundry:compat/create/alloys/brass' },
    { id: /^modernfoundry:tools\/materials\/(casting\/)?cobalt(\/|$)/ },
    { id: /^mugsmp:tinkers\/palier_2\// },
    // Botania : la plaque ouvre le terracier. Le champ de mana-flux donne de l'électricité
    // et le moteur à mana remplace ceux de Create.
    { output: 'botania:terra_plate' },
    { output: 'botania:mana_fluxfield' },
    { output: 'botania:mana_motor' },
    // Hostile Neural Networks : la simulation. Entraîner un modèle à la main reste libre.
    { output: 'hostilenetworks:sim_chamber' },
    // Alex's Caves : la foreuse magnétique mine toute seule, comme celles de Create
    { output: 'alexscaves:quarry' },
    // Mekanism et Applied Energistics 2 : les premières machines
    { output: /^mekanism:(steel_casing|metallurgic_infuser)$/ },
    { output: /^mekanismgenerators:(heat|wind|solar)_generator$/ },
    { output: /^ae2:(charger|inscriber|growth_accelerator)$/ }
  ],
  3: [
    // Table d'enchantement : le palier 2 s'arrête à la puissance 65
    { id: 'apothic_enchanting:infusion/deepshelf' },
    { id: 'apothic_enchanting:echoing_deepshelf' },
    { id: 'apothic_enchanting:soul_touched_deepshelf' },
    { id: 'apothic_enchanting:echoing_sculkshelf' },
    { id: 'apothic_enchanting:soul_touched_sculkshelf' },
    // Big Cannons
    { output: 'createbigcannons:cannon_mount' },
    { output: 'createbigcannons:fixed_cannon_mount' },
    { output: 'createbigcannons:cannon_carriage' },
    { output: 'createbigcannons:cannon_builder' },
    { output: 'createbigcannons:cannon_drill' },
    { output: 'createbigcannons:casting_sand' },
    // Ore Excavation
    { output: 'createoreexcavation:drilling_machine' },
    { output: 'createoreexcavation:extractor' },
    { output: 'createoreexcavation:sample_drill' },
    // Mechanical Extruder : pierres metalliques infinies reservees au palier 3
    { id: 'create_mechanical_extruder:extruding/ochrum' },
    { id: 'create_mechanical_extruder:extruding/crimsite' },
    { id: 'create_mechanical_extruder:extruding/asurine' },
    { id: 'create_mechanical_extruder:extruding/veridium' },
    // Psi : CAD supérieurs
    { output: 'psi:cad_assembly_ebony_psimetal' },
    { output: 'psi:cad_assembly_ivory_psimetal' },
    { output: 'psi:ebony_psimetal' },
    { output: 'psi:ivory_psimetal' },
    // Occultism : craies rouge, arc-en-ciel et du vide
    { output: 'occultism:chalk_red_impure' },
    { output: 'occultism:chalk_red' },
    { output: 'occultism:chalk_rainbow' },
    { output: 'occultism:chalk_void' },
    { id: 'occultism:ritual/misc_chalk_rainbow' },
    { id: 'occultism:ritual/misc_chalk_void' },
    { id: 'occultism:spirit_fire/chalk_red' },
    // Malum : métaux du vide
    { output: 'malum:malignant_lead' },
    { output: 'malum:malignant_pewter_ingot' },
    { id: 'malum:spirit_infusion/malignant_pewter_ingot' },
    { id: 'malum:void_favor/malignant_lead' },
    // Apotheosis : augmentation
    { output: 'apotheosis:augmenting_table' },
    { output: 'apotheosis:sigil_of_enhancement' },
    // Modular Golems : grand golem de métal
    // (le corps seulement : le gabarit sert à tous les golems et aux établis)
    { output: 'modulargolems:metal_golem_body' },
    // Charms : tous les charmes de niveau 2
    { output: /^charms:.+_2_charm$/ },
    // DeepNull émeraude : stockage presque infini. Son panneau sert à toutes ses recettes.
    { output: 'deepnullreforged:deep_null_panel_5' },
    // Tinkers' Construct : grande fonderie et alliages de cobalt
    { id: 'modernfoundry:smeltery/casting/scorched/foundry_controller' },
    { id: /^modernfoundry:smeltery\/alloys\/molten_(manyullyn|hepatizon|queens_slime)$/ },
    { id: /^modernfoundry:tools\/materials\/(casting\/)?(manyullyn|hepatizon|queens_slime)(\/|$)/ },
    { id: /^mugsmp:tinkers\/palier_3\// },
    // Botania : le portail d'Alfheim, et avec lui l'élémentium et le gardien de Gaïa
    { output: 'botania:alfheim_portal' },
    // Hostile Neural Networks : le butin sans combat, et les matières de l'End
    { output: 'hostilenetworks:loot_fabricator' },
    { id: 'hostilenetworks:living_matter/nether_to_ender' },
    { id: 'hostilenetworks:living_matter/extraterrestrial/end_stone' },
    { id: 'hostilenetworks:living_matter/extraterrestrial/chorus_fruit' },
    // Alex's Caves : les armes les plus fortes, l'appel du Luxtructosaurus et le four nucléaire
    { output: 'alexscaves:raygun' },
    { output: 'alexscaves:extinction_spear' },
    { output: 'alexscaves:dreadbow' },
    { output: 'alexscaves:ominous_catalyst' },
    { output: 'alexscaves:nuclear_furnace_component' },
    // Mekanism : les machines qui multiplient les minerais. Le palier 2 garde l'infuseur,
    // les câbles et tuyaux de base, le chauffage, l'éolienne et le petit panneau solaire.
    { output: /^mekanism:(crusher|enrichment_chamber|energized_smelter|precision_sawmill|osmium_compressor|combiner|purification_chamber|electrolytic_separator|rotary_condensentrator|pressurized_reaction_chamber|formulaic_assemblicator|nutritional_liquifier|painting_machine|pigment_(extractor|mixer)|thermal_evaporation_.+|resistive_heater|fuelwood_heater|fluidic_plenisher)$/ },
    { output: /^mekanism:(basic|advanced|elite)_(tier_installer|.+_factory|induction_(cell|provider))$/ },
    { output: /^mekanism:(induction_(casing|port)|dynamic_(tank|valve))$/ },
    { output: /^mekanism:(advanced|elite)_(control_circuit|universal_cable|mechanical_pipe|pressurized_tube|logistical_transporter|thermodynamic_conductor|energy_cube|fluid_tank|chemical_tank|bin)$/ },
    { output: /^mekanism:(alloy_(reinforced|atomic)|upgrade_.+)$/ },
    { output: /^mekanism:(cardboard_box|atomic_disassembler|electric_bow|scuba_(mask|tank)|free_runners(_armored)?)$/ },
    { output: /^mekanismgenerators:(advanced_solar_generator|bio_generator|gas_burning_generator)$/ },
    // Obsidienne et pierre lumineuse raffinées : la fonderie de Tinkers les coulait sans machine
    { output: /^mekanism:ingot_refined_(obsidian|glowstone)$/ },
    { id: /^modernfoundry:(compat\/refined_(obsidian|glowstone)_ingot|smeltery\/alloys\/molten_refined_(obsidian|glowstone))$/ },
    // Applied Energistics 2 : le réseau. Le palier 2 garde le quartz, les presses, les
    // processeurs, le chargeur et les câbles.
    { output: /^ae2:(chest|drive|controller|(cable_)?energy_acceptor|(dense_)?energy_cell|vibration_chamber|crystal_resonance_generator|(cable_)?interface|(cable_)?pattern_provider|molecular_assembler|crafting_(unit|accelerator|monitor|terminal)|(1|4|16|64)k_crafting_storage|io_port|cell_workbench|flawless_budding_quartz|(formation|annihilation)_(core|plane)|(import|export|storage)_bus|.*level_emitter|.*toggle_bus|(pattern_(access|encoding)_)?terminal|(storage|conversion)_monitor|.+_p2p_tunnel|(portable_)?(item|fluid)_(storage_)?cell_(1|4|16|64)k|cell_component_(1|4|16|64)k|(item|fluid)_cell_housing|view_cell|blank_pattern|.+_card|network_tool)$/ },
    // Ses addons : flux, produits chimiques, énergie cinétique, demandes, cuisine et tunnels
    { mod: 'appflux' },
    { mod: 'appmek' },
    { mod: 'appliedcreate' },
    { mod: 'merequester' },
    { mod: 'ae2importexportcard' },
    { mod: 'appliedcooking' },
    { mod: 'betterp2p' },
    { mod: 'createstockbridge' },
    { output: /^createappliedkinetics:(me_proxy|energy_provider)$/ },
    // EvilCraft : la troisième promesse ouvre les infusions les plus fortes (garmonbozia, têtes de
    // wither). L'orbe chargé par la foudre sert aux deux masses et au bâton de nécromancien.
    { id: 'evilcraft:crafting/promise_tier_3' },
    { id: 'evilcraft:environmental_accumulator/inverted_potentia_empowered' },
    { output: /^evilcraft:(mace_of_distortion|mace_of_destruction|necromancer_staff)$/ },
    // Le four spirituel donne le butin d'une créature sans combat, le réanimateur son œuf
    { output: 'evilcraft:spirit_furnace' },
    { output: 'evilcraft:spirit_reanimator' }
  ],
  4: [
    // Table d'enchantement : le palier 3 s'arrête à la puissance 80
    { id: 'apothic_enchanting:endshelf' },
    { id: 'apothic_enchanting:pearl_endshelf' },
    { id: 'apothic_enchanting:draconic_endshelf' },
    // Create Aeronautics : tout ce qui fait décoller. L'assembleur physique et
    // les véhicules terrestres restent libres.
    { output: 'aeronautics:propeller_bearing' },
    { output: 'aeronautics:gyroscopic_propeller_bearing' },
    { output: 'aeronautics:smart_propeller' },
    { output: 'aeronautics:andesite_propeller' },
    { output: 'aeronautics:wooden_propeller' },
    { output: 'aeronautics:adjustable_burner' },
    { output: 'aeronautics:steam_vent' },
    { id: 'aeronautics:mixing/levitite_blend' },
    // Tout ce qui se fabrique avec une élytre (Create Jetpack, ailes d'Icarus)
    { input: 'minecraft:elytra' },
    // L'élytre de Silent Gear se fabrique sans élytre : son plan est verrouillé
    { output: 'silentgear:elytra_blueprint' },
    { output: 'silentgear:elytra_template' },
    // Occultism : ce rituel donne des carapaces de shulker sans passer par l'End
    { id: 'occultism:ritual/possess_weak_shulker' },
    // Silent's Gems : téléporteurs (gemmes, redstone, ancre et lieur). Avant ce
    // palier, trains et bateaux restent le moyen de voyager.
    { output: /^silentgems:(.+_)?teleporter(_anchor|_linker)?$/ },
    // Charms : la lévitation fait voler. Le charme de chute lente demande une élytre.
    { output: 'charms:levitation_charm' },
    // DeepNull : cette amélioration partage le contenu à distance, comme le stockage sans fil d'Occultism
    { output: 'deepnullreforged:ender_upgrade' },
    // Tom's Simple Storage : la console ouverte de loin. La console simple (16 blocs) reste libre.
    { output: 'toms_storage:adv_wireless_terminal' },
    // Tinkers' Construct : tout ce qui fait planer, la copie d'élytre et l'outil incassable
    { id: 'modernfoundry:tools/armor/slimelytra' },
    { id: 'modernfoundry:tools/building/elytra_copying' },
    { id: 'modernfoundry:tools/modifiers/ability/wings' },
    { id: 'modernfoundry:tools/modifiers/ability/unbreakable' },
    { id: /^mugsmp:tinkers\/palier_4\// },
    // Botania : la tiare fait voler. Le lingot de Gaïa ouvre le second combat et les reliques.
    { output: 'botania:flight_tiara' },
    { output: 'botania:gaia_ingot' },
    // Hostile Neural Networks : vingt-cinq simulations à la fois
    { output: 'hostilenetworks:data_center' },
    // Alex's Caves : la cape fait voler dix secondes, la bombe creuse 48 blocs à la ronde,
    // et l'œuf donne un Tremorzilla qui obéit
    { output: 'alexscaves:cloak_of_darkness' },
    { output: 'alexscaves:nuclear_bomb' },
    { output: 'alexscaves:tremorzilla_egg' },
    // Alex's Mobs : la table échange un objet contre un autre
    { output: 'alexsmobs:transmutation_table' },
    // Mekanism : téléportation, stockage à distance et mineur numérique. Le noyau est
    // verrouillé lui-même : l'End ouvre au palier 3 et donne déjà des carapaces de shulker.
    { output: /^mekanism:ultimate_.+$/ },
    { output: /^mekanism:(teleportation_core|teleporter|teleporter_frame|portable_teleporter|quantum_entangloporter|(portable_)?qio_.+|digital_miner|robit|chargepad)$/ },
    // MekaSuit, Meka-Tool et tout ce qui vole ou tue de loin
    { output: /^mekanism:(jetpack(_armored)?|hdpe_elytra|flamethrower|meka_tool|mekasuit_.+|module_.+|modification_station|laser|laser_amplifier|laser_tractor_beam|seismic_vibrator)$/ },
    // Minerais multipliés par quatre et par cinq, chimie lourde et antimatière
    { output: /^mekanism:(chemical_(infuser|oxidizer|injection_chamber|dissolution_chamber|washer|crystallizer)|.+_injecting_factory|isotopic_centrifuge|solar_neutron_activator|antiprotonic_nucleosynthesizer|sps_.+|supercharged_coil|boiler_.+|superheating_element|pressure_disperser)$/ },
    // Mekanism Generators : fission, turbine et fusion
    { output: /^mekanismgenerators:(fission_.+|control_rod_assembly|fusion_.+|reactor_glass|hohlraum|laser_focus_matrix|turbine_.+|rotational_complex|electromagnetic_coil|saturating_condenser|module_.+)$/ },
    // Applied Energistics 2 : accès à distance, anneaux quantiques, stockage spatial et canon
    { output: /^ae2:(condenser|matter_cannon|wireless_.+|quantum_(ring|link)|spatial_.+|256k_crafting_storage|.+_256k)$/ },
    // Ses addons les plus forts, et les très grandes cellules des autres
    { mod: 'ae2wtlib' },
    { mod: 'extendedae' },
    { mod: 'extendedae_plus' },
    { mod: 'appbot' },
    { mod: 'megacells' },
    { mod: 'advanced_ae' },
    { mod: 'aeinfinitybooster' },
    { mod: 'applieddelight' },
    { output: /^megacells:.+$/ },
    { output: /^(appmek|appflux|appliedcreate|merequester):(.*(256k|1m|4m|16m|64m|256m)(_.+)?|wireless_.+)$/ },
    // EvilCraft : le balai volant. Ses pièces se fabriquent avant, l'assemblage attend ce palier.
    { id: 'evilcraft:special/combine_broom_part' }
  ]
}

// Les lunes spéciales d'Enhanced Celestials (lune de sang, des moissons, bleue)
// n'apparaissent qu'à partir de ce palier.
const MUGSMP_LUNES_PALIER = 2

// Butin retiré des coffres tant que le palier n'est pas ouvert. Le Nether est
// fermé au palier 1, mais des coffres de surface contiennent du netherite.
const MUGSMP_BUTIN = {
  2: [/^minecraft:netherite_/, 'minecraft:ancient_debris', 'minecraft:blaze_rod', 'minecraft:blaze_powder']
}

// Aucune élytre ne se porte avant ce palier, celles des mods comprises (tout
// objet de torse dont l'identifiant contient « elytra »). On en trouve dès
// l'End (palier 3) : elles restent des trophées jusque-là.
const MUGSMP_ELYTRE_PALIER = 4

// Draconic Evolution, le mod de fin de saison, est fermé à part des paliers.
// Rien ne s'y fabrique tant qu'un administrateur n'a pas lancé
// /palier draconic ouvrir, possible une fois le dernier palier atteint.
// Ses minerais et le butin du dragon se ramassent avant, sans servir à rien.
function mugsmpDraconicOuvert(etat) {
  return etat.palier >= MUGSMP_PALIER_MAX && etat.draconic
}

function mugsmpNom(id) {
  return MUGSMP_SUIVIS[id].nom
}

function mugsmpEstUnOeil(idObjet) {
  let id = String(idObjet)
  return id.indexOf('endrem:') === 0 && id.lastIndexOf('_eye') === id.length - 4
}

function mugsmpEtat() {
  let etat = { palier: 1, boss: {}, draconic: false }
  let lu = mugsmpComOuvrir(MUGSMP_ETAT)
  if (lu) {
    if (lu.palier) etat.palier = Math.max(1, Math.min(MUGSMP_PALIER_MAX, Math.floor(Number(lu.palier))))
    if (lu.draconic) etat.draconic = true
    if (lu.boss) {
      Object.keys(MUGSMP_SUIVIS).forEach(id => {
        if (lu.boss[id]) etat.boss[id] = true
      })
    }
  }
  return etat
}

function mugsmpEcrire(etat) {
  mugsmpComGarder(MUGSMP_ETAT, { palier: etat.palier, boss: etat.boss, draconic: etat.draconic })
  mugsmpApparitions(etat.palier)
  mugsmpLiaisons(etat.palier)
}

// Liste des boss qu'il reste à vaincre pour ouvrir le palier.
function mugsmpBossManquants(palier, etat) {
  let regle = MUGSMP_BOSS[palier]
  if (!regle) return []
  let manquants = regle.tous.filter(id => !etat.boss[id]).map(mugsmpNom)
  if (regle.un.length > 0 && !regle.un.some(id => etat.boss[id])) {
    manquants.push('un parmi : ' + regle.un.map(mugsmpNom).join(', '))
  }
  return manquants
}

function mugsmpYeux(etat) {
  let porteurs = Object.keys(MUGSMP_SUIVIS).filter(id => MUGSMP_SUIVIS[id].oeil)
  return {
    obtenus: porteurs.filter(id => etat.boss[id]).length,
    total: porteurs.length,
    restants: porteurs.filter(id => !etat.boss[id])
  }
}

function mugsmpResume(etat) {
  let lignes = ['Palier actuel : ' + etat.palier + ' sur ' + MUGSMP_PALIER_MAX]
  let yeux = mugsmpYeux(etat)
  lignes.push('Yeux de l\'End obtenus : ' + yeux.obtenus + ' sur ' + yeux.total + ' (le portail en demande 12)')
  if (yeux.restants.length > 0) {
    lignes.push('Boss qui portent encore un œil : ' + yeux.restants.map(mugsmpNom).join(', '))
    lignes.push('Pour savoir où les trouver : §e/palier yeux')
  }
  if (etat.palier >= MUGSMP_PALIER_MAX) {
    lignes.push('La suite : la chasse aux géants, §e/geants')
    return lignes
  }
  let suivant = etat.palier + 1
  let manquants = mugsmpBossManquants(suivant, etat)
  if (manquants.length > 0) {
    lignes.push('Pour ouvrir le palier ' + suivant + ', il reste à vaincre : ' + manquants.join(' ; '))
    let regle = MUGSMP_BOSS[suivant]
    regle.tous.concat(regle.un).filter(id => !etat.boss[id]).forEach(id => {
      let piste = mugsmpPisteTexte(mugsmpNom(id))
      if (piste) lignes.push(piste)
    })
  } else {
    lignes.push('Le palier ' + suivant + ' peut être ouvert par un administrateur.')
  }
  return lignes
}

// Où trouver les boss qui portent encore un œil, parmi ceux du palier actuel.
function mugsmpPistesYeux(etat) {
  let noms = mugsmpYeux(etat).restants.map(mugsmpNom)
  let ouverts = MUGSMP_PISTES.filter(piste => piste.palier <= etat.palier && noms.indexOf(piste.nom) >= 0)
  if (ouverts.length === 0) return ['Aucun boss à œil ne reste à trouver pour l\'instant.']
  return ['Boss à œil accessibles maintenant :'].concat(ouverts.map(piste => mugsmpPisteTexte(piste.nom)))
}

// Recettes : tout ce qui appartient à un palier fermé est retiré, et les yeux
// ne se fabriquent jamais.
ServerEvents.recipes(event => {
  // KubeJS combine les filtres de la liste par un OU. Un seul parcours
  // évite de relancer une recherche pour chaque objet du palier.
  let filtres = [{ output: /^endrem:.*_eye$/ }]
  let etat = mugsmpEtat()
  let palier = etat.palier
  if (!mugsmpDraconicOuvert(etat)) filtres.push({ mod: 'draconicevolution' })
  Object.keys(MUGSMP_RECETTES).forEach(cle => {
    if (palier < Number(cle)) {
      filtres = filtres.concat(MUGSMP_RECETTES[cle])
    }
  })
  event.remove(filtres)
})

// L'enchantement Reaper de Draconic reste absent de la table tant que le mod est fermé.
ServerEvents.tags('enchantment', event => {
  if (!mugsmpDraconicOuvert(mugsmpEtat())) event.remove('minecraft:non_treasure', 'draconicevolution:reaper')
})

// Butin : les objets d'un palier fermé sont retirés des coffres.
LootJS.modifiers(event => {
  let palier = mugsmpEtat().palier
  Object.keys(MUGSMP_BUTIN).forEach(cle => {
    if (palier < Number(cle)) {
      let coffres = event.addTableModifier(/.*:chests\/.*/)
      MUGSMP_BUTIN[cle].forEach(objet => coffres.removeLoot(objet))
    }
  })
  // Des bâtiments de surface sont décorés de blocs de netherite.
  if (palier < 2) event.addBlockModifier(['minecraft:netherite_block', 'minecraft:ancient_debris']).removeLoot('*')
})

// Boss : à la première victoire, on note le boss et son œil tombe sur place.
// L'œil au sol ne disparaît pas avec le temps et ne craint ni le feu, ni la
// lave, ni les explosions.
EntityEvents.death(event => {
  let id = String(event.entity.type)
  let suivi = MUGSMP_SUIVIS[id]
  if (!suivi) return
  // Un laser de Mekanism tue un boss tout seul : il faut le combattre.
  if (event.source && String(event.source.getType()) === 'mekanism.laser') return
  let etat = mugsmpEtat()
  if (etat.boss[id]) return
  etat.boss[id] = true
  mugsmpEcrire(etat)
  event.server.tell('[MugSMP] ' + suivi.nom + ' a été vaincu pour la première fois !')
  if (suivi.oeil) {
    let objet = event.level.createEntity('minecraft:item')
    objet.item = Item.of(suivi.oeil)
    objet.setPosition(event.entity.x, event.entity.y + 0.5, event.entity.z)
    objet.mergeNbt({ Invulnerable: true, Age: -32768, PickupDelay: 40, Glowing: true })
    objet.spawn()
    let yeux = mugsmpYeux(etat)
    event.server.tell('[MugSMP] Il a lâché un œil de l\'End : ' + yeux.obtenus + ' sur ' + yeux.total + '.')
  }
  if (etat.palier < MUGSMP_PALIER_MAX && mugsmpBossManquants(etat.palier + 1, etat).length === 0) {
    event.server.tell('[MugSMP] Tous les boss du palier ' + (etat.palier + 1) + ' sont vaincus.')
  }
})

// Un œil jeté ou tombé d'un inventaire reste indestructible.
EntityEvents.spawned(event => {
  let entite = event.entity
  if (String(entite.type) !== 'minecraft:item') return
  if (!entite.item || !mugsmpEstUnOeil(entite.item.id)) return
  entite.mergeNbt({ Invulnerable: true, Age: -32768 })
})

// Dimensions : un joueur qui entre dans une dimension fermée est renvoyé au
// point d'apparition du monde. Les joueurs en mode créatif ne sont pas concernés.
// Livre de quêtes : la quête « Palier N » de chaque palier ouvert est validée
// par le serveur, à l'ouverture pour les joueurs connectés et à la connexion
// pour les autres. Identifiants donnés par tools/build_quests.py.
const MUGSMP_QUETES = {
  2: '27F0BF55EDA5B218',
  3: '45C594487A04A220',
  4: '1EDE0DFD03C10132'
}

function mugsmpQuetes(serveur, cible) {
  let palier = mugsmpEtat().palier
  Object.keys(MUGSMP_QUETES).forEach(cle => {
    if (palier >= Number(cle)) {
      serveur.runCommandSilent('ftbquests change_progress ' + cible + ' complete ' + MUGSMP_QUETES[cle])
    }
  })
}

PlayerEvents.loggedIn(event => {
  mugsmpQuetes(event.server, event.player.username)
})

// Créatures qui n'apparaissent pas avant leur palier.
// Blaze : sans lui, pas de brûleur ni de laiton, et des structures de surface en
// font apparaître. Pégase : c'est une monture qui vole.
const MUGSMP_CREATURES_PALIER = {
  'minecraft:blaze': 2,
  'mobs_of_mythology:pegasus': 4
}

// Monstres qui se mettent à apparaître tout seuls à chaque palier. Le palier 1
// ressemble au jeu de base ; ce qui n'est cité nulle part apparaît dès le début.
// Seules les apparitions naturelles, les patrouilles et les hordes sont
// concernées : donjons, générateurs, rituels et boss ne changent pas.
// Le tri est fait par mugsmp-correctif (Apparitions.java), sans coût ici.
const MUGSMP_APPARITIONS = {
  // Variantes de zombies et de squelettes, premières bêtes des mods
  2: [
    'rottencreatures:frostbitten', 'rottencreatures:swampy', 'rottencreatures:mummy', 'rottencreatures:undead_miner',
    'rottencreatures:burned', 'rottencreatures:glacial_hunter',
    'graveyard:ghoul', 'graveyard:revenant', 'graveyard:skeleton_creeper', 'graveyard:acolyte',
    'graveyard:corrupted_pillager', 'graveyard:corrupted_vindicator',
    'goety:frayed', 'goety:rattled', 'goety:web_spider', 'goety:icy_spider',
    'goety:warlock', 'goety:heretic', 'goety:maverick', 'goety:reprobate',
    'species:ghoul', 'species:wicked', 'species:leaf_hanger',
    'mobs_of_mythology:kobold', 'mobs_of_mythology:kobold_warrior', 'mobs_of_mythology:sporeling',
    'mobs_of_mythology:chupacabra', 'mowziesmobs:foliaath', 'legendary_monsters:bomber', 'yungscavebiomes:ice_cube',
    'quark:forgotten', 'quark:wraith',
    'alexsmobs:centipede_head', 'alexsmobs:murmur', 'alexsmobs:guster', 'alexsmobs:skreecher'
  ],
  // Gros monstres, dangereux même en diamant
  3: [
    'mutantmonsters:mutant_zombie', 'mutantmonsters:mutant_skeleton', 'mutantmonsters:mutant_creeper',
    'graveyard:nightmare', 'goety:wraith', 'goety:muck_wraith',
    'species:quake', 'species:bewereager', 'species:droul', 'species:cliff_hanger',
    'mobs_of_mythology:basilisk', 'mowziesmobs:naga', 'mowziesmobs:umvuthana_raptor', 'mowziesmobs:elokosa_howler',
    'rottencreatures:dead_beard', 'rottencreatures:immortal'
  ],
  // Les pires
  4: [
    'mutantmonsters:mutant_enderman', 'graveyard:reaper', 'goety:reaper', 'goety:necromancer', 'mobs_of_mythology:drake'
  ]
}

// Donne au mod la liste des monstres encore bloqués. Rappelé à chaque changement de palier.
function mugsmpApparitions(palier) {
  let bloques = []
  Object.keys(MUGSMP_APPARITIONS).forEach(cle => {
    if (Number(cle) > palier) bloques = bloques.concat(MUGSMP_APPARITIONS[cle])
  })
  try {
    Java.loadClass('fr.mugsmp.correctif.Apparitions').bloquer(String(bloques.join(' ')))
  } catch (erreur) {
    console.error('MugSMP : apparitions par palier indisponibles, tous les monstres apparaissent. ' + erreur)
  }
}

// Tom's Simple Storage : deux connecteurs de câble posés contre une balise relient des coffres
// à distance, même entre dimensions. Coupé avant le palier 4, puis rendu au réglage du mod.
const MUGSMP_LIAISONS_PALIER = 4

function mugsmpLiaisons(palier) {
  try {
    let reglages = Java.loadClass('com.tom.storagemod.Config')
    reglages.get().invLinkBeaconLvl = palier >= MUGSMP_LIAISONS_PALIER ? reglages.SERVER.invLinkBeaconLvl.get() : -1
  } catch (erreur) {
    console.error('MugSMP : liaisons à distance de Tom\'s Simple Storage non réglées. ' + erreur)
  }
}

// Reliques de Relics et d'Artifacts. Elles ne sortent que des coffres de structure et des mimics.
// Relics en mettait dans un coffre sur cinq, et Artifacts un mimic dans trois campements sur dix.
const MUGSMP_RELIQUES_CHANCE = 0.05
const MUGSMP_RELIQUES_MIMICS = 0.1

function mugsmpReliques() {
  try {
    Java.loadClass('it.hurts.sskirillss.relics.init.RelicsConfigs').LOOT_CONFIG.setRelicGenChance(MUGSMP_RELIQUES_CHANCE)
    Java.loadClass('artifacts.Artifacts').CONFIG.general.campsite.mimicChance.set(MUGSMP_RELIQUES_MIMICS)
  } catch (erreur) {
    console.error('MugSMP : rareté des reliques non réglée. ' + erreur)
  }
}

ServerEvents.loaded(event => {
  mugsmpApparitions(mugsmpEtat().palier)
  mugsmpLiaisons(mugsmpEtat().palier)
  mugsmpReliques()
})

EntityEvents.spawned(event => {
  let requis = MUGSMP_CREATURES_PALIER[String(event.entity.type)]
  if (!requis || mugsmpEtat().palier >= requis) return
  event.cancel()
})

// Lunes : tant que le palier n'est pas ouvert, toute lune spéciale est
// remplacée par une lune normale, vérifiée toutes les secondes la nuit.
ServerEvents.tick(event => {
  let serveur = event.server
  if (serveur.tickCount % 20 !== 0) return
  if (mugsmpEtat().palier >= MUGSMP_LUNES_PALIER) return
  // getDayTime() et pas dayTime : sans parenthèses, KubeJS rend la fonction et
  // non l'heure. En pleine nuit seulement : de jour, setLunarEvent met l'heure
  // à 13000, et le jour ne se lèverait jamais.
  let heure = Number(serveur.overworld().getDayTime()) % 24000
  if (!(heure >= 12550 && heure <= 23000)) return
  serveur.runCommandSilent('execute in minecraft:overworld run enhancedcelestials2core setLunarEvent enhancedcelestials2core:default')
})

// Élytre, jetpack et armures volantes : retirés du torse et rendus dans l'inventaire
// tant que le palier n'est pas ouvert.
const MUGSMP_TORSES_VOLANTS = [
  'mekanism:jetpack', 'mekanism:jetpack_armored', 'mekanism:mekasuit_bodyarmor', 'advanced_ae:quantum_chestplate'
]

function mugsmpElytre(joueur) {
  if (joueur.isCreative() || joueur.isSpectator()) return
  let torse = joueur.getChestArmorItem()
  if (!torse) return
  let id = String(torse.id)
  if (id.indexOf('elytra') < 0 && MUGSMP_TORSES_VOLANTS.indexOf(id) < 0) return
  if (mugsmpEtat().palier >= MUGSMP_ELYTRE_PALIER) return
  let copie = torse.copy()
  joueur.setChestArmorItem('minecraft:air')
  joueur.give(copie)
  joueur.tell('[MugSMP] ' + (id.indexOf('elytra') < 0 ? 'Cet équipement' : 'L\'élytre') + ' ne se porte qu\'à partir du palier ' + MUGSMP_ELYTRE_PALIER + '.')
}

// Potion de vol (Apothic Attributes) : elle se brasse dès l'End. Son effet est
// retiré tant que le palier de l'élytre n'est pas ouvert.
function mugsmpPotionVol(serveur, joueur) {
  if (joueur.isCreative() || joueur.isSpectator()) return
  if (mugsmpEtat().palier >= MUGSMP_ELYTRE_PALIER) return
  serveur.runCommandSilent('effect clear ' + joueur.username + ' apothic_attributes:flying')
}

// Élytre de Silent Gear : elle ne se porte plus dans l'emplacement d'accessoire
// « dos », qui échapperait au contrôle du torse.
ServerEvents.tags('item', event => {
  event.remove('curios:back', 'silentgear:elytra')
})

// Tout le reste de ce qui vole avant ce palier : plastron « Ailé » d'Apotheosis,
// sort des ailes d'ange, pégase, subterranodon, endergrade, balai d'EvilCraft, et grande abeille hors de la Bumblezone.
const MUGSMP_MONTURES_VOLANTES = [
  'mobs_of_mythology:pegasus', 'the_bumblezone:beehemoth', 'alexscaves:subterranodon', 'alexsmobs:endergrade',
  'evilcraft:broom'
]

function mugsmpGardeVol(joueur) {
  let plane = joueur.isFallFlying()
  let monture = joueur.getVehicle()
  let volante = monture ? MUGSMP_MONTURES_VOLANTES.indexOf(String(monture.type)) >= 0 : false
  if (!plane && !volante) return
  if (joueur.isCreative() || joueur.isSpectator()) return
  if (mugsmpEtat().palier >= MUGSMP_ELYTRE_PALIER) return
  if (volante && String(joueur.level.dimension).indexOf('the_bumblezone:the_bumblezone') >= 0) return
  if (plane) joueur.stopFallFlying()
  if (volante) joueur.stopRiding()
  joueur.potionEffects.add('minecraft:slow_falling', 200, 0, false, false)
  joueur.tell('[MugSMP] On ne vole qu\'à partir du palier ' + MUGSMP_ELYTRE_PALIER + '.')
}

PlayerEvents.tick(event => {
  let joueur = event.player
  if (event.server.tickCount % 10 === 0) mugsmpGardeVol(joueur)
  if (event.server.tickCount % 40 !== 0) return
  mugsmpElytre(joueur)
  mugsmpPotionVol(event.server, joueur)
  let dimension = String(joueur.level.dimension)
  let requis = 0
  let ici = ''
  Object.keys(MUGSMP_DIMENSIONS).forEach(cle => {
    if (dimension !== cle && !dimension.endsWith(' ' + cle + ']')) return
    requis = MUGSMP_DIMENSIONS[cle]
    ici = cle
  })
  if (!requis) return
  if (joueur.isCreative() || joueur.isSpectator()) return
  if (mugsmpEtat().palier >= requis) {
    mugsmpExploitEntree(joueur, ici)
    return
  }
  let spawn = event.server.overworld().getSharedSpawnPos()
  event.server.runCommandSilent(
    'execute in minecraft:overworld run tp ' + joueur.username + ' ' + spawn.getX() + ' ' + spawn.getY() + ' ' + spawn.getZ()
  )
  joueur.tell('[MugSMP] Cette dimension s\'ouvrira au palier ' + requis + '.')
})

// Musique d'interlude jouée à tous les joueurs quand un palier s'ouvre. Les
// fichiers viennent de tools/build_musiques.py ; sans eux, on
// n’entend que le son de succès. Le volume suit le réglage « Blocs musicaux ».
function mugsmpMusique(serveur, palier) {
  serveur.runCommandSilent('stopsound @a music')
  serveur.runCommandSilent('execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 1')
  serveur.runCommandSilent('execute as @a at @s run playsound mugsmp:interlude_' + palier + ' record @s ~ ~ ~ 1 1')
}

// Commandes : /palier pour tout le monde ; /palier musique <n>, /palier ouvrir, /palier forcer,
// /palier set <n>, /palier oeil <nom> et /palier draconic ouvrir|fermer pour les administrateurs.
ServerEvents.commandRegistry(event => {
  const Commands = event.commands

  let afficher = contexte => {
    mugsmpResume(mugsmpEtat()).forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
    return 1
  }

  let ouvrir = (contexte, forcer) => {
    let etat = mugsmpEtat()
    if (etat.palier >= MUGSMP_PALIER_MAX) {
      contexte.source.sendSystemMessage(Text.of('Le dernier palier est déjà ouvert.'))
      return 0
    }
    let suivant = etat.palier + 1
    let manquants = mugsmpBossManquants(suivant, etat)
    if (!forcer && manquants.length > 0) {
      contexte.source.sendSystemMessage(Text.of('Le palier ' + suivant + ' ne peut pas encore s\'ouvrir.'))
      mugsmpResume(etat).forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
      return 0
    }
    etat.palier = suivant
    mugsmpEcrire(etat)
    let serveur = contexte.source.server
    serveur.tell('[MugSMP] Le palier ' + suivant + ' est ouvert pour tout le serveur !')
    serveur.tell('[MugSMP] De nouveaux monstres, plus dangereux, apparaissent maintenant.')
    serveur.runCommandSilent('title @a title {"text":"Palier ' + suivant + '","color":"gold"}')
    mugsmpQuetes(serveur, '@a')
    mugsmpMusique(serveur, suivant)
    serveur.players.forEach(joueur => mugsmpDiscordEnvoyer(joueur, suivant))
    // Pas de /reload ici : avec autant de mods, il fige le serveur et fait
    // recharger JEI chez tous les joueurs. Les recettes et les coffres du
    // palier suivent au redémarrage.
    serveur.tell('[MugSMP] Les nouvelles recettes arrivent au prochain redémarrage du serveur.')
    contexte.source.sendSystemMessage(Text.of('Redémarre le serveur quand tu veux pour ouvrir les recettes. Ne fais pas /reload, ça fige tout.'))
    return 1
  }

  // Secours : redonne un œil perdu (tombé dans le vide, joueur parti avec).
  let oeil = Commands.literal('oeil').requires(source => source.hasPermission(2))
  Object.keys(MUGSMP_SUIVIS).forEach(id => {
    let objet = MUGSMP_SUIVIS[id].oeil
    if (!objet) return
    oeil.then(
      Commands.literal(objet.replace('endrem:', '')).executes(contexte => {
        if (!contexte.source.isPlayer()) {
          contexte.source.sendSystemMessage(Text.of('Depuis la console, tape : give <pseudo> ' + objet))
          return 0
        }
        contexte.source.server.runCommandSilent('give ' + contexte.source.getTextName() + ' ' + objet)
        contexte.source.sendSystemMessage(Text.of('Œil redonné : ' + objet + ' (' + MUGSMP_SUIVIS[id].nom + ').'))
        return 1
      })
    )
  })

  // Essai : joue l'interlude d'un palier sans l'ouvrir.
  let musique = Commands.literal('musique').requires(source => source.hasPermission(2))
  Object.keys(MUGSMP_BOSS).forEach(cle => {
    musique.then(
      Commands.literal(cle).executes(contexte => {
        mugsmpMusique(contexte.source.server, cle)
        return 1
      })
    )
  })

  // Réglage libre, vers le haut ou vers le bas, sans annonce ni musique. Les
  // boss vaincus et les quêtes déjà validées ne bougent pas.
  let regler = Commands.literal('set').requires(source => source.hasPermission(2))
  // Palier 1, puis ceux qui ont une condition d'ouverture (2, 3 et 4).
  let numeros = ['1'].concat(Object.keys(MUGSMP_BOSS))
  numeros.forEach(cle => {
    let choisi = Number(cle)
    regler.then(
      Commands.literal(cle).executes(contexte => {
        let serveur = contexte.source.server
        let etat = mugsmpEtat()
        let avant = etat.palier
        if (avant === choisi) {
          contexte.source.sendSystemMessage(Text.of('Le serveur est déjà au palier ' + choisi + '.'))
          return 0
        }
        etat.palier = choisi
        mugsmpEcrire(etat)
        if (choisi > avant) mugsmpQuetes(serveur, '@a')
        serveur.players.forEach(joueur => mugsmpDiscordEnvoyer(joueur, choisi))
        contexte.source.sendSystemMessage(Text.of('Palier ' + avant + ' -> ' + choisi + '. Les recettes et les coffres suivront au prochain redémarrage du serveur (pas de /reload).'))
        return 1
      })
    )
  })

  let draconic = Commands.literal('draconic').requires(source => source.hasPermission(2))
  let reglerDraconic = (contexte, ouvert) => {
    let etat = mugsmpEtat()
    if (ouvert && etat.palier < MUGSMP_PALIER_MAX) {
      contexte.source.sendSystemMessage(Text.of('Draconic Evolution ne s\'ouvre qu\'au palier ' + MUGSMP_PALIER_MAX + '.'))
      return 0
    }
    etat.draconic = ouvert
    mugsmpEcrire(etat)
    contexte.source.sendSystemMessage(Text.of('Draconic Evolution est ' + (ouvert ? 'ouvert' : 'fermé') + '. Les recettes suivront au prochain redémarrage du serveur (pas de /reload).'))
    return 1
  }
  draconic.then(Commands.literal('ouvrir').executes(contexte => reglerDraconic(contexte, true)))
  draconic.then(Commands.literal('fermer').executes(contexte => reglerDraconic(contexte, false)))

  event.register(
    Commands.literal('palier')
      .executes(afficher)
      .then(
        Commands.literal('yeux').executes(contexte => {
          mugsmpPistesYeux(mugsmpEtat()).forEach(ligne => contexte.source.sendSystemMessage(Text.of(ligne)))
          return 1
        })
      )
      .then(
        Commands.literal('ouvrir')
          .requires(source => source.hasPermission(2))
          .executes(contexte => ouvrir(contexte, false))
      )
      .then(
        Commands.literal('forcer')
          .requires(source => source.hasPermission(2))
          .executes(contexte => ouvrir(contexte, true))
      )
      .then(regler)
      .then(draconic)
      .then(oeil)
      .then(musique)
  )
})
