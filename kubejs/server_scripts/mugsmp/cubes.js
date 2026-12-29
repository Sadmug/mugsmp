// MugSMP - Chance Cubes : ce que les cubes ont le droit de tirer au hasard.
//
// Le mod pioche normalement parmi tous les objets et tous les liquides du jeu.
// Notre correctif le limite aux étiquettes « mugsmp:surprises » remplies ici.
// Les surprises coupées (objets trop forts, inventaire vidé, zones entières
// effacées) sont dans config/chancecubes/global_rewards.json.

// Mods dont tous les objets peuvent sortir d'un cube.
const MUGSMP_CUBES_MODS = /^(minecraft|farmersdelight|handcrafted|supplementaries):/

// Objets de ces mods qui n'en sortent jamais : objets du mode créatif, œufs
// d'apparition, et tout ce qui appartient au Nether avancé ou à l'End.
const MUGSMP_CUBES_JAMAIS = [
  /^minecraft:.*(command_block|structure_|spawn_egg|netherite|shulker|end_portal|_spawner|chorus|purpur|end_stone|end_rod|end_crystal|infested_).*/,
  /^minecraft:(air|bedrock|barrier|light|jigsaw|debug_stick|knowledge_book|spawner|vault|reinforced_deepslate|budding_amethyst|petrified_oak_slab|farmland|frogspawn|player_head)$/,
  /^minecraft:(ancient_debris|nether_star|beacon|elytra|dragon_egg|dragon_head|dragon_breath|heavy_core|mace|enchanted_golden_apple|totem_of_undying|trident|conduit|ender_eye|wither_skeleton_skull|popped_chorus_fruit)$/
]

ServerEvents.tags('item', event => {
  event.add('mugsmp:surprises', MUGSMP_CUBES_MODS)
  event.remove('mugsmp:surprises', MUGSMP_CUBES_JAMAIS)
})

ServerEvents.tags('fluid', event => {
  event.add('mugsmp:surprises', ['minecraft:water', 'minecraft:lava'])
})
