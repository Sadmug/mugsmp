package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.networking.*;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.ticking.*;
import appeng.parts.AEBasePart;
import com.extendedae_plus.ae.wireless.endpoint.GenericNodeEndpointImpl;
import com.extendedae_plus.api.bridge.InterfaceWirelessLinkBridge;
import com.extendedae_plus.util.wireless.ChannelCardConnectionController;
import com.glodblock.github.extendedae.common.parts.base.PartSpecialStorageBus;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/**
 * La carte de canal se posait dans les bus de stockage par étiquette, par mod et précis d'ExtendedAE, sans rien faire.
 */
@Mixin(value = PartSpecialStorageBus.class, remap = false)
public abstract class LienBusSpecialMixin implements InterfaceWirelessLinkBridge {
    @Unique private ChannelCardConnectionController mugsmp$lien;
    public ChannelCardConnectionController eap$getChannelCardController() {
        if (mugsmp$lien == null) {
            PartSpecialStorageBus moi = (PartSpecialStorageBus) (Object) this;
            mugsmp$lien = new ChannelCardConnectionController(moi::getUpgrades, () -> { IGridNode n = moi.getActionableNode(); return n == null ? null : n.getOwningPlayerProfileId(); },
                () -> new GenericNodeEndpointImpl(() -> moi.getHost().getBlockEntity(), moi::getActionableNode), () -> moi.getHost().markForUpdate(),
                () -> { IGridNode n = moi.getActionableNode(); if (n != null && n.getGrid() != null) n.getGrid().getTickManager().wakeDevice(n); }, moi::isClientSide);
            if (moi.getHost() != null && moi.getHost().getBlockEntity() != null) ChannelCardConnectionController.register(moi.getHost().getBlockEntity(), mugsmp$lien);
        }
        return mugsmp$lien;
    }
    @Inject(method = "upgradesChanged", at = @At("TAIL"))
    private void mugsmp$carte(CallbackInfo ci) {
        eap$getChannelCardController().onUpgradesChanged();
    }
    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void mugsmp$charge(CompoundTag t, HolderLookup.Provider r, CallbackInfo ci) {
        eap$getChannelCardController().onLoaded();
    }
    @ModifyReturnValue(method = "getTickingRequest", at = @At("RETURN"))
    private TickingRequest mugsmp$debout(TickingRequest q) {
        return eap$shouldKeepTicking() ? new TickingRequest(q.minTickRate(), q.maxTickRate(), false) : q;
    }
    @ModifyReturnValue(method = "tickingRequest", at = @At("RETURN"))
    private TickRateModulation mugsmp$relie(TickRateModulation r) {
        if (!eap$shouldKeepTicking()) return r;
        eap$handleDelayedInit();
        return r == TickRateModulation.SLEEP ? TickRateModulation.SLOWER : r;
    }
}
