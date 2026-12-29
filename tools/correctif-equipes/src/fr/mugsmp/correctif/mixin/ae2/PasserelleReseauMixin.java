package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.networking.IManagedGridNode;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Create demande le stock de la passerelle dès le premier tick, avant que son réseau ME existe : le serveur plantait. */
@Pseudo
@Mixin(targets = "com.tom.stockbridge.ae.AbstractAEStockBridgeBlockEntity", remap = false)
public abstract class PasserelleReseauMixin {
    @Shadow @Final protected IManagedGridNode mainNode;

    @Inject(method = "fetchSummaryFromPackager", at = @At("HEAD"), cancellable = true)
    private void mugsmp$pasEncoreDeReseau(CallbackInfoReturnable<InventorySummary> cir) {
        if (mainNode.getGrid() == null) cir.setReturnValue(InventorySummary.EMPTY);
    }
}
