package fr.mugsmp.correctif.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.worldgen.lithostitched.impl.worldgen.biomeinjector.internal.InjectorBiomeSource;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Suite de GrottesSourceMixin. TerraBlender copie la carte de biomes pour chaque morceau de monde :
 * la graine et la dimension doivent déjà être notées sur la carte d'origine à ce moment-là.
 */
@Mixin(value = ChunkStep.class, priority = 2000)
abstract class GrottesEtapeMixin {
    @ModifyExpressionValue(method = "ac_rememberSampledLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;getBiomeSource()Lnet/minecraft/world/level/biome/BiomeSource;"))
    private static BiomeSource mugsmp$carteOrigine(BiomeSource carte) {
        return carte instanceof InjectorBiomeSource enveloppe ? enveloppe.rootDelegate() : carte;
    }
}
