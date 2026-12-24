package fr.mugsmp.correctif.mixin;

import dev.ithundxr.createnumismatics.content.backend.Coin;
import dev.ithundxr.createnumismatics.content.backend.IDeductable;
import dev.ithundxr.createnumismatics.content.backend.behaviours.SliderStylePriceBehaviour;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Un distributeur qui achète comparait un nombre de pièces à un nombre de
 * dinars : avec 1 dinar en banque il payait quand même 4 096. On compte les
 * pièces manquantes en dinars, et un prix négatif ne paie rien.
 */
@Mixin(value = SliderStylePriceBehaviour.class, remap = false)
public abstract class DistributeurSansArgentMixin {
    @Shadow @Final protected EnumMap<Coin, Integer> prices;
    @Shadow @Final protected Function<Coin, Integer> getCount;

    @Inject(method = "getMaxAvailablePayOut", at = @At("HEAD"), cancellable = true)
    private void mugsmp$compterEnDinars(int fois, IDeductable compte, CallbackInfoReturnable<Integer> retour) {
        long reste = compte == null ? 0 : compte.getMaxWithdrawal();
        EnumMap<Coin, Integer> pris = new EnumMap<>(Coin.class);
        for (int n = 0; n < fois; n++) {
            for (Map.Entry<Coin, Integer> piece : this.prices.entrySet()) {
                int prix = piece.getValue();
                int dispo = Math.max(0, this.getCount.apply(piece.getKey()) - pris.getOrDefault(piece.getKey(), 0));
                int manque = Math.max(0, prix - dispo);
                long dinars = (long) manque * piece.getKey().value;
                if (prix < 0 || dinars > reste) {
                    retour.setReturnValue(n);
                    return;
                }
                reste -= dinars;
                pris.merge(piece.getKey(), prix - manque, Integer::sum);
            }
        }
        retour.setReturnValue(fois);
    }
}
