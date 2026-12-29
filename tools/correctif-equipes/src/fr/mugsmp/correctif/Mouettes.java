package fr.mugsmp.correctif;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * Une lunchbox compte comme de la nourriture pour le jeu, puisqu'on mange dedans. Les mouettes
 * partaient donc avec la boîte et tout son contenu. Rien de ce qui contient des objets n'est
 * volable, ni ce que liste l'étiquette mugsmp:interdit_aux_mouettes.
 */
public final class Mouettes {
    private static final TagKey<Item> INTERDIT = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("mugsmp", "interdit_aux_mouettes"));

    private Mouettes() {}

    public static boolean interdit(ItemStack pile) {
        return pile.is(INTERDIT) || pile.has(DataComponents.CONTAINER) || pile.has(DataComponents.BUNDLE_CONTENTS)
                || pile.getCapability(Capabilities.ItemHandler.ITEM) != null;
    }
}
