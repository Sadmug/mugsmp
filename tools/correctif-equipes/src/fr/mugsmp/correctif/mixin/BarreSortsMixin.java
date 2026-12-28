package fr.mugsmp.correctif.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import fr.mugsmp.correctif.client.BarreSorts;
import io.redspace.ironsspellbooks.gui.overlays.SpellBarOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** La barre des sorts et celle des classes se calaient chacune à sa façon, donc jamais l'une sur l'autre. */
@Mixin(value = SpellBarOverlay.class, remap = false)
abstract class BarreSortsMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lio/redspace/ironsspellbooks/gui/overlays/SpellBarOverlay;prepTranslucency()V"))
    private void mugsmp$aligne(GuiGraphics dessin, DeltaTracker temps, CallbackInfo ci,
                               @Local(index = 8) LocalIntRef x, @Local(index = 9) LocalIntRef y) {
        int[] coin = BarreSorts.coin(dessin.guiWidth(), dessin.guiHeight());
        if (coin == null) return;
        x.set(coin[0]);
        y.set(coin[1]);
    }
}
