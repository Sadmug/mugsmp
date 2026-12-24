package fr.mugsmp.correctif.mixin.fluidite;

import com.naocraftlab.skins.runtime.CapeProviderCoordinator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sans le fournisseur de capes « Sneaky », NCL Skins recopie les 4 096 pixels du skin à
 * chaque lecture, puis jette la copie. On lui répond « déjà fait » dans ce cas précis.
 */
@Mixin(value = CapeProviderCoordinator.class, remap = false)
public abstract class NclCopieSkinMixin {
    @Shadow
    private boolean currentSneakyPreparation() {
        throw new AssertionError();
    }

    @Inject(method = "hasSkinTexture", at = @At("HEAD"), cancellable = true)
    private void mugsmp$pasDeCopieInutile(String skin, CallbackInfoReturnable<Boolean> cir) {
        if (!this.currentSneakyPreparation()) {
            cir.setReturnValue(true);
        }
    }
}
