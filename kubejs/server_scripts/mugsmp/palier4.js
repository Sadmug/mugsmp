// MugSMP - palier 4: these recipes need a material from the End.
// Generated from the mods' own recipes with one ingredient swapped, so costs stay as designed.
// Flight (Stuff 'N Additions jetpacks), Create Nuclear, and Occultism's infinite ores and
// wireless storage. Create Jetpack and Icarus wings already need an elytra.
ServerEvents.recipes(event => {
  // Les recettes d'origine partent toujours. Celles d'ici n'existent qu'à partir du
  // palier 4 : une carapace trouvée plus tôt ne sert donc à rien.
  event.remove({ id: 'create_sa:copper_propeler_recipe' })
  event.remove({ id: 'create_sa:andesite_jetpack_recipe' })
  event.remove({ id: 'create_sa:brass_jetpack_recipe' })
  event.remove({ id: 'create_sa:curios_jetpack_recipe' })
  event.remove({ id: 'createnuclear:mechanical_crafting/reactor_controller' })
  event.remove({ id: 'occultism:ritual/craft_dimensional_mineshaft' })
  event.remove({ id: 'occultism:crafting/storage_controller' })
  if (mugsmpEtat().palier < 4) return

  // Stuff 'N Additions copper jetpack
  event.custom({"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["010", "020", "343"], "key": {"0": {"tag": "c:ingots/copper"}, "1": {"item": "create:cogwheel"}, "2": {"item": "create_sa:hydraulic_engine"}, "3": {"item": "create:fluid_tank"}, "4": {"item": "minecraft:shulker_shell"}}, "result": {"id": "create_sa:copper_jetpack_chestplate", "count": 1}}).id('mugsmp:palier4/copper_propeler_recipe')

  // Stuff 'N Additions andesite jetpack
  event.custom({"type": "create:mechanical_crafting", "accept_mirrored": false, "category": "misc", "pattern": ["02120", "32423", "35653"], "key": {"0": {"item": "create:cogwheel"}, "1": {"item": "create:belt_connector"}, "2": {"item": "create:andesite_alloy"}, "3": {"item": "create:encased_fan"}, "4": {"item": "create_sa:heat_engine"}, "5": {"tag": "c:ingots/zinc"}, "6": {"item": "minecraft:shulker_shell"}}, "result": {"count": 1, "id": "create_sa:andesite_jetpack_chestplate"}}).id('mugsmp:palier4/andesite_jetpack_recipe')

  // Stuff 'N Additions brass jetpack
  event.custom({"type": "create:mechanical_crafting", "accept_mirrored": false, "category": "misc", "pattern": ["12121", "32423", " 252 "], "key": {"1": {"item": "create:cogwheel"}, "2": {"tag": "c:ingots/brass"}, "3": {"item": "create:encased_fan"}, "4": {"item": "create_sa:steam_engine"}, "5": {"item": "minecraft:shulker_shell"}}, "result": {"count": 1, "id": "create_sa:brass_jetpack_chestplate"}}).id('mugsmp:palier4/brass_jetpack_recipe')

  // Stuff 'N Additions curios jetpack
  event.custom({"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "curios"}], "type": "create:sequenced_assembly", "ingredient": {"item": "create_sa:steam_engine"}, "loops": 2, "results": [{"chance": 29.0, "id": "create_sa:curios_jetpack"}, {"chance": 8.0, "id": "create:brass_sheet"}, {"chance": 8.0, "id": "create:andesite_alloy"}, {"chance": 5.0, "id": "create:cogwheel"}, {"chance": 2.0, "id": "create:shaft"}, {"chance": 1.0, "id": "minecraft:iron_ingot"}], "sequence": [{"type": "create:deploying", "ingredients": [{"item": "create_sa:incomplete_curios_jetpack"}, {"item": "create:encased_fan"}], "results": [{"id": "create_sa:incomplete_curios_jetpack"}]}, {"type": "create:deploying", "ingredients": [{"item": "create_sa:incomplete_curios_jetpack"}, {"item": "minecraft:shulker_shell"}], "results": [{"id": "create_sa:incomplete_curios_jetpack"}]}, {"type": "create:deploying", "ingredients": [{"item": "create_sa:incomplete_curios_jetpack"}, {"item": "create:shaft"}], "results": [{"id": "create_sa:incomplete_curios_jetpack"}]}, {"type": "create:deploying", "ingredients": [{"item": "create_sa:incomplete_curios_jetpack"}, {"item": "create:cogwheel"}], "results": [{"id": "create_sa:incomplete_curios_jetpack"}]}], "transitional_item": {"id": "create_sa:incomplete_curios_jetpack"}}).id('mugsmp:palier4/curios_jetpack_recipe')

  // Create Nuclear reactor controller
  event.custom({"type": "create:mechanical_crafting", "accept_mirrored": true, "category": "misc", "key": {"C": {"item": "createnuclear:reactor_casing"}, "N": {"item": "minecraft:netherite_ingot"}, "O": {"item": "create:content_observer"}, "T": {"item": "create:electron_tube"}, "V": {"item": "minecraft:shulker_box"}, "X": {"item": "minecraft:nether_star"}}, "pattern": ["CCCCC", "CNONC", "CTXTC", "CNVNC", "CCCCC"], "result": {"count": 1, "id": "createnuclear:reactor_controller"}}).id('mugsmp:palier4/mechanical_crafting_reactor_controller')

  // Occultism dimensional mineshaft (infinite ores)
  event.custom({"type": "occultism:ritual", "activation_item": {"item": "occultism:book_of_binding_bound_djinni"}, "duration": 150, "ingredients": [{"item": "minecraft:shulker_shell"}, {"type": "neoforge:compound", "children": [{"item": "occultism:otherstone"}, {"item": "occultism:otherrock"}]}, {"type": "neoforge:compound", "children": [{"item": "occultism:otherstone"}, {"item": "occultism:otherrock"}]}, {"type": "neoforge:compound", "children": [{"item": "occultism:otherstone"}, {"item": "occultism:otherrock"}]}, {"tag": "c:ingots/gold"}, {"tag": "c:storage_blocks/iesnium"}, {"item": "occultism:spirit_attuned_crystal"}], "pentacle_id": "occultism:craft_djinni", "result": {"count": 1, "id": "occultism:dimensional_mineshaft"}, "ritual_dummy": {"count": 1, "id": "occultism:ritual_dummy/craft_dimensional_mineshaft"}, "ritual_type": "occultism:craft"}).id('mugsmp:palier4/ritual_craft_dimensional_mineshaft')

  // Occultism wireless storage controller
  event.custom({"type": "minecraft:crafting_shaped", "category": "misc", "key": {"b": {"item": "occultism:storage_controller_base"}, "d": {"item": "occultism:dimensional_matrix"}, "s": {"item": "minecraft:shulker_shell"}}, "pattern": ["s", "d", "b"], "result": {"count": 1, "id": "occultism:storage_controller"}}).id('mugsmp:palier4/crafting_storage_controller')
})
