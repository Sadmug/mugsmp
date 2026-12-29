package fr.mugsmp.correctif.mixin.ae2;

import fr.mugsmp.correctif.Boussole;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sans météorite connue alentour (Nether, End, Aether), la boussole d'AE2 regardait 120 000 chunks un par un à
 * chaque déplacement. Les registres vides sont maintenant écartés d'un coup ; la réponse est la même.
 */
@Pseudo
@Mixin(targets = "appeng.server.services.compass.ServerCompassService", remap = false)
public abstract class BoussoleMixin {
    @Inject(method = "findClosestMeteoriteChunk", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$rienAlentour(ServerLevel monde, ChunkPos ici, CallbackInfoReturnable<ChunkPos> cir) {
        if (Boussole.rienAlentour(monde, ici)) cir.setReturnValue(null);
    }
}
