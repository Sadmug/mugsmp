package fr.mugsmp.correctif.mixin.fluidite;

import com.anthonyhilyard.equipmentcompare.gui.ComparisonTooltips;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Apotheosis et Equipment Compare affichaient chacun leur comparaison sur la même touche, l'une sur l'autre.
 * Seule reste celle d'Apotheosis, qui compare des objets du même type et tient compte de la place à l'écran.
 */
@Mixin(ComparisonTooltips.class)
abstract class ComparaisonDoubleMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$uneSeule(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
