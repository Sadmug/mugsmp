package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.helpers.patternprovider.PatternProviderLogic;
import com.extendedae_plus.api.bridge.InterfaceWirelessLinkBridge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Les machines reliées par une carte de canal s'endormaient pour de bon quand l'émetteur était absent un instant. */
@Pseudo
@Mixin(targets = {"appeng.helpers.patternprovider.PatternProviderLogic$Ticker"}, remap = false)
public abstract class LienFournisseurMixin {
    @Shadow @Final PatternProviderLogic this$0;

    @Inject(method = "tickingRequest(Lappeng/api/networking/IGridNode;I)Lappeng/api/networking/ticking/TickRateModulation;", at = @At("RETURN"), cancellable = true)
    private void mugsmp$garderLeLien(IGridNode noeud, int ticks, CallbackInfoReturnable<TickRateModulation> cir) {
        if (!((Object) this$0 instanceof InterfaceWirelessLinkBridge lien)) return;
        lien.eap$handleDelayedInit();
        lien.eap$updateWirelessLink();
        if (lien.eap$shouldKeepTicking() && cir.getReturnValue() == TickRateModulation.SLEEP) cir.setReturnValue(TickRateModulation.SLOWER);
    }
}
