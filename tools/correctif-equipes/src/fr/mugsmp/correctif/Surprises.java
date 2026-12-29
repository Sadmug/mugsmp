package fr.mugsmp.correctif;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

/** Tirages au hasard de Chance Cubes, limités à nos étiquettes « mugsmp:surprises » (kubejs/server_scripts/mugsmp/cubes.js). */
public final class Surprises {
    private static final ResourceLocation ETIQUETTE = ResourceLocation.fromNamespaceAndPath("mugsmp", "surprises");
    private static final RandomSource HASARD = RandomSource.create();

    private Surprises() {}

    /** Un élément de l'étiquette, ou « secours » si elle est vide. */
    public static <T> T tirer(Registry<T> registre, T secours) {
        List<Holder<T>> choix = registre.getTag(TagKey.create(registre.key(), ETIQUETTE))
                .map(HolderSet.Named::stream).map(s -> s.toList()).orElse(List.of());
        return choix.isEmpty() ? secours : choix.get(HASARD.nextInt(choix.size())).value();
    }

    public static net.minecraft.world.item.Item objet() {
        return tirer(BuiltInRegistries.ITEM, net.minecraft.world.item.Items.APPLE);
    }

    public static net.minecraft.world.level.material.Fluid liquide() {
        return tirer(BuiltInRegistries.FLUID, net.minecraft.world.level.material.Fluids.WATER);
    }
}
