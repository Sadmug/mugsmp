package fr.mugsmp.correctif.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Une touche retirée (-1) ou mise sur la souris (0 à 7) n'existe pas au clavier. Create la demande quand même
 * dans ses infobulles, et la recherche du menu créatif, qui les lit dans un autre fil, fermait le jeu.
 */
@Mixin(InputConstants.class)
public abstract class ToucheAbsenteMixin {
    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$toucheAbsente(long fenetre, int touche, CallbackInfoReturnable<Boolean> cir) {
        // Bornes du clavier pour GLFW : GLFW_KEY_SPACE et GLFW_KEY_LAST.
        if (touche < 32 || touche > 348) cir.setReturnValue(false);
    }
}
