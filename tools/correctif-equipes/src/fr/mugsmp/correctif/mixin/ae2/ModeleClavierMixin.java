package fr.mugsmp.correctif.mixin.ae2;

import com.extendedae_plus.network.CreateCtrlQPatternC2SPacket;
import com.extendedae_plus.network.RequestProvidersListC2SPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Créer un modèle depuis JEI plantait sur un serveur dédié, et le modèle vide était perdu. */
@Pseudo
@Mixin(targets = "com.extendedae_plus.network.CreateCtrlQPatternC2SPacket", remap = false)
public abstract class ModeleClavierMixin {
    @Redirect(method = "lambda$handle$2", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private static void mugsmp$surPlace(CustomPacketPayload paquet, CustomPacketPayload[] suite, IPayloadContext contexte, CreateCtrlQPatternC2SPacket message) {
        RequestProvidersListC2SPacket.handle(RequestProvidersListC2SPacket.INSTANCE, contexte);
    }
}
