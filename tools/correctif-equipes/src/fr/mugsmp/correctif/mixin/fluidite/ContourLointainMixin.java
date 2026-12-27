package fr.mugsmp.correctif.mixin.fluidite;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Le jeu cesse de dessiner un monstre de taille humaine vers 67 blocs, contour compris, alors qu'un boss
 * d'Apotheosis est annoncé à 140. Un monstre qui brille se voit d'aussi loin que l'annonce.
 */
@Mixin(Entity.class)
abstract class ContourLointainMixin {
    @Shadow
    protected abstract boolean getSharedFlag(int drapeau);

    @Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
    private void mugsmp$voirDeLoin(double distanceCarree, CallbackInfoReturnable<Boolean> cir) {
        if (distanceCarree < 160.0 * 160.0 && this.getSharedFlag(6) && (Object) this instanceof Mob) {
            cir.setReturnValue(true);
        }
    }
}
