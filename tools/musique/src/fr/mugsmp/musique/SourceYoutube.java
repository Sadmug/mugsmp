package fr.mugsmp.musique;

import java.io.IOException;
import java.net.Proxy;
import java.net.URL;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import gg.moonflower.etched.api.record.TrackData;
import gg.moonflower.etched.api.sound.download.SoundDownloadSource;
import gg.moonflower.etched.api.util.DownloadProgressListener;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.ResourceManager;

/** Liens YouTube dans la table de gravure : le disque garde le lien SoundCloud du morceau trouvé. */
public final class SourceYoutube implements SoundDownloadSource {
    @Override
    public Collection<URL> resolveUrl(String url, DownloadProgressListener suivi, Proxy proxy) throws IOException {
        throw new IOException("Le son YouTube est lu par MugSMP Musique");
    }

    @Override
    public Collection<TrackData> resolveTracks(String url, DownloadProgressListener suivi, Proxy proxy) throws IOException {
        Correspondance.Morceau m = Correspondance.trouver(url, proxy);
        return List.of(new TrackData(m.lien(), m.artiste(), Component.literal(m.titre())));
    }

    @Override
    public Optional<String> resolveAlbumCover(String url, DownloadProgressListener suivi, Proxy proxy, ResourceManager res) {
        return Optional.empty();
    }

    @Override
    public boolean isValidUrl(String url) { return LienYoutube.estYoutube(url); }

    @Override
    public boolean isTemporary(String url) { return true; }

    @Override
    public String getApiName() { return "YouTube"; }
}
