package fr.mugsmp.correctif.mixin;

import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.dakotapride.garnished.registry.JEI.GarnishedJEI", remap = false)
public abstract class GarnishedJeiMixin {
    // loadCategories enregistre déjà toutes les catégories et conserve leur liste.
    @Inject(method = "registerCategories", cancellable = true, require = 0,
        at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/dakotapride/garnished/registry/JEI/GarnishedJEI;loadCategories(Lmezz/jei/api/registration/IRecipeCategoryRegistration;)V"))
    private void mugsmp$uneSeuleInscription(CallbackInfo ci) {
        ci.cancel();
    }
}
