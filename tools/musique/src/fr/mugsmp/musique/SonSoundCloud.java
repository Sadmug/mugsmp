package fr.mugsmp.musique;

import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.URI;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import com.google.gson.JsonObject;
import gg.moonflower.etched.api.sound.source.AudioSource;
import gg.moonflower.etched.api.util.DownloadProgressListener;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;

/** La source de son donnée à Etched pour un lien SoundCloud ou YouTube. */
public record SonSoundCloud(JsonObject piste, Proxy proxy) implements AudioSource {
    public static boolean concerne(String url) {
        if (LienYoutube.estYoutube(url)) return true;
        try {
            String h = URI.create(url).getHost();
            return h != null && (h.equals("soundcloud.com") || h.endsWith(".soundcloud.com"));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static CompletableFuture<AudioSource> ouvrir(String url, DownloadProgressListener suivi, Proxy proxy) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (suivi != null) suivi.progressStartRequest(Component.translatable("sound_source.etched.requesting", "SoundCloud"));
                String lien = LienYoutube.estYoutube(url) ? Correspondance.trouver(url, proxy).lien() : url;
                return new SonSoundCloud(ApiSoundCloud.piste(lien, proxy), proxy);
            } catch (IOException e) {
                throw new CompletionException("SoundCloud : " + e.getMessage(), e);
            }
        }, Util.nonCriticalIoPool());
    }

    @Override
    public CompletableFuture<InputStream> openStream() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return new FluxWav(piste, proxy, Util.nonCriticalIoPool());
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        }, Util.nonCriticalIoPool());
    }
}
