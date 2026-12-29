package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.networking.*;
import com.extendedae_plus.ae.wireless.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
/**
 * Couper un lien sans fil déjà coupé créait un réseau fantôme, calculé à chaque tick jusqu'au redémarrage.
 */
@Mixin(value = {WirelessSlaveLink.class, LabelLink.class}, remap = false)
public abstract class LienMortMixin {
    @WrapOperation(method = {"updateStatus", "destroyConnection"}, at = @At(value = "INVOKE", target = "Lappeng/api/networking/IGridConnection;destroy()V"))
    private void mugsmp$vivant(IGridConnection c, Operation<Void> o) {
        if (c.a().getConnections().contains(c) || c.b().getConnections().contains(c)) o.call(c);
    }
}
