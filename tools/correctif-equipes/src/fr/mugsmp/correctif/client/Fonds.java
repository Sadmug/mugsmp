package fr.mugsmp.correctif.client;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** Le décor derrière chaque boss, sur les feuilles et dans l'écran : un bloc du jeu qui rappelle son lieu. */
final class Fonds {
    /** Assombri, pour que le boss ressorte. */
    static final float TEINTE = 0.68F;
    /** Côté d'un bloc, en unités de la feuille ou en pixels de l'écran. */
    static final int BLOC = 16;

    private static final Map<String, String> BLOCS = Map.ofEntries(
        Map.entry("mowziesmobs:ferrous_wroughtnaut", "mossy_stone_bricks"),
        Map.entry("mowziesmobs:frostmaw", "packed_ice"),
        Map.entry("minecraft:elder_guardian", "dark_prismarine"),
        Map.entry("illagerinvasion:invoker", "dark_oak_planks"),
        Map.entry("bosses_of_mass_destruction:lich", "stone_bricks"),
        Map.entry("bosses_of_mass_destruction:void_blossom", "moss_block"),
        Map.entry("irons_spellbooks:dead_king", "deepslate_tiles"),
        Map.entry("cataclysm:the_leviathan", "prismarine_bricks"),
        Map.entry("cataclysm:ancient_remnant", "cut_sandstone"),
        Map.entry("cataclysm:ignis", "red_nether_bricks"),
        Map.entry("cataclysm:netherite_monstrosity", "netherrack"),
        Map.entry("cataclysm:the_harbinger", "smooth_stone"),
        Map.entry("bosses_of_mass_destruction:gauntlet", "nether_bricks"),
        Map.entry("twilightforest:hydra", "mossy_cobblestone"),
        Map.entry("minecraft:wither", "soul_sand"),
        Map.entry("undergarden:forgotten_guardian", "deepslate"),
        Map.entry("minecraft:ender_dragon", "end_stone"),
        Map.entry("cataclysm:maledictus", "blue_ice"),
        Map.entry("cataclysm:scylla", "oxidized_copper"),
        Map.entry("cataclysm:ender_guardian", "end_stone_bricks"),
        Map.entry("bosses_of_mass_destruction:obsidilith", "end_stone"),
        Map.entry("legendary_monsters:annihilation_pursuer", "purpur_block"),
        Map.entry("aether:sun_spirit", "gilded_blackstone"),
        Map.entry("eternal_starlight:lunar_monstrosity", "amethyst_block"));

    private Fonds() {
    }

    static ResourceLocation de(String boss) {
        return ResourceLocation.withDefaultNamespace("textures/block/" + BLOCS.getOrDefault(boss, "stone") + ".png");
    }
}
