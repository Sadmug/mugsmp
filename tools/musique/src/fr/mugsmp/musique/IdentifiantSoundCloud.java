package fr.mugsmp.musique;

import java.io.IOException;
import java.net.Proxy;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** L'identifiant public que le site SoundCloud donne à chaque visiteur dans sa page d'accueil. */
public final class IdentifiantSoundCloud {
    private static final Pattern PAGE = Pattern.compile("\"hydratable\":\"apiClient\",\"data\":\\{\"id\":\"([A-Za-z0-9_-]+)\"");
    private static final long DUREE = 30 * 60_000L;
    private static String id;
    private static long lu;

    private IdentifiantSoundCloud() {}

    public static synchronized String lire(Proxy proxy) throws IOException {
        if (id == null || System.currentTimeMillis() - lu > DUREE) {
            Matcher m = PAGE.matcher(ApiSoundCloud.texte("https://soundcloud.com/", proxy));
            if (!m.find()) throw new IOException("SoundCloud a changé : identifiant introuvable");
            id = m.group(1);
            lu = System.currentTimeMillis();
        }
        return id;
    }

    /** Oublie un identifiant refusé, sauf si quelqu'un l'a déjà remplacé. */
    public static synchronized void oublier(String refuse) {
        if (refuse == null || refuse.equals(id)) id = null;
    }
}
