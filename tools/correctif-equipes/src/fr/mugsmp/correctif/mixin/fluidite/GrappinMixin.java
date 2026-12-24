package fr.mugsmp.correctif.mixin.fluidite;

import net.furtitwo.createstuffadditions.client.GrapplinChainRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Le grappin de Create Stuff & Additions regarde les mains de toutes les créatures à chaque image. Seuls les joueurs s'en servent. */
@Mixin(value = GrapplinChainRenderer.class, remap = false)
public abstract class GrappinMixin {
    @Redirect(
        method = "renderChains",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;"))
    private static Iterable<?> mugsmp$joueursSeulement(ClientLevel monde) {
        return monde.players();
    }
}
