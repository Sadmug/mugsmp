package fr.mugsmp.musique.mixin;

import java.io.IOException;
import java.net.Proxy;

import fr.mugsmp.musique.IdentifiantSoundCloud;
import gg.moonflower.etched.common.sound.download.SoundCloudIdTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Etched cherche l'identifiant dans un script où SoundCloud n'en met plus de valable. */
@Mixin(value = SoundCloudIdTracker.class, remap = false)
public abstract class IdentifiantMixin {
    @Inject(method = "fetch", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$identifiant(Proxy proxy, CallbackInfoReturnable<String> cir) {
        try {
            cir.setReturnValue(IdentifiantSoundCloud.lire(proxy));
        } catch (IOException e) {
            // On laisse Etched essayer à sa façon.
        }
    }

    @Inject(method = "invalidate", at = @At("HEAD"))
    private static void mugsmp$oublier(CallbackInfo ci) { IdentifiantSoundCloud.oublier(null); }
}
