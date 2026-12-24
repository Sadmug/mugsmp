package fr.mugsmp.correctif.mixin.fluidite;

import dev.latvian.mods.kubejs.client.highlight.HighlightRenderer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Le surligneur de KubeJS (une touche d'opérateur) efface quatre images plein écran et en
 * recopie une à chaque image, même sans rien surligner. Sans ces images, il ne fait rien.
 */
@Mixin(value = HighlightRenderer.class, remap = false)
public abstract class KubeSurligneurMixin {
    @Inject(method = "loadPostChains", at = @At("HEAD"), cancellable = true)
    private void mugsmp$sansSurligneur(Minecraft jeu, CallbackInfo ci) {
        ci.cancel();
    }
}
