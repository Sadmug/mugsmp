package fr.mugsmp.correctif.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.worldgen.lithostitched.impl.worldgen.biomeinjector.internal.InjectorBiomeSource;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Alex's Caves cherche à quel monde appartient chaque carte de biomes. Lithostitched enveloppe
 * cette carte pour y ajouter des biomes : la grotte ne reconnaît plus la sienne et n'apparaît jamais.
 * On lui montre la carte d'origine. La priorité doit rester au-dessus de celle d'Alex's Caves.
 */
@Mixin(value = MultiNoiseBiomeSource.class, priority = 2000)
abstract class GrottesSourceMixin {
    @ModifyExpressionValue(method = "ac_resolveOwningLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;getBiomeSource()Lnet/minecraft/world/level/biome/BiomeSource;"))
    private BiomeSource mugsmp$carteOrigine(BiomeSource carte) {
        return carte instanceof InjectorBiomeSource enveloppe ? enveloppe.rootDelegate() : carte;
    }
}
