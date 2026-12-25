package fr.mugsmp.musique.mixin;

import java.net.Proxy;
import java.util.concurrent.CompletableFuture;

import fr.mugsmp.musique.SonSoundCloud;
import gg.moonflower.etched.api.sound.download.SoundSourceManager;
import gg.moonflower.etched.api.sound.source.AudioSource;
import gg.moonflower.etched.api.util.DownloadProgressListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** SoundCloud ne sert plus de MP3 : Etched ne sait plus lire ses liens. On les lit nous-mêmes en AAC. */
@Mixin(value = SoundSourceManager.class, remap = false)
public abstract class LectureMixin {
    @Inject(method = "getAudioSource", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$lireAac(String url, DownloadProgressListener suivi, Proxy proxy, AudioSource.AudioFileType type,
                                       CallbackInfoReturnable<CompletableFuture<AudioSource>> cir) {
        if (SonSoundCloud.concerne(url)) cir.setReturnValue(SonSoundCloud.ouvrir(url, suivi, proxy));
    }
}
