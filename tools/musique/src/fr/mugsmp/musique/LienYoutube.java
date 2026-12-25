package fr.mugsmp.musique;

import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reconnaît les liens YouTube, YouTube Music et youtu.be. */
public final class LienYoutube {
    private static final Pattern VIDEO = Pattern.compile("(?:[?&]v=|^/(?:shorts|live|embed)/)([A-Za-z0-9_-]{11})(?![A-Za-z0-9_-])");
    private static final Pattern COURT = Pattern.compile("^/([A-Za-z0-9_-]{11})/?$");

    private LienYoutube() {}

    private static URI lire(String url) {
        try {
            URI u = new URI(url.trim());
            String s = u.getScheme(), h = u.getHost();
            if (h == null || s == null || !(s.equalsIgnoreCase("https") || s.equalsIgnoreCase("http"))) return null;
            h = h.toLowerCase(java.util.Locale.ROOT);
            return h.equals("youtu.be") || h.equals("youtube.com") || h.endsWith(".youtube.com") ? u : null;
        } catch (java.net.URISyntaxException | NullPointerException e) {
            return null;
        }
    }

    public static boolean estYoutube(String url) { return lire(url) != null; }

    /** L'identifiant de la vidéo, ou null (playlist, chaîne, accueil...). */
    public static String video(String url) {
        URI u = lire(url);
        if (u == null || u.getRawPath() == null) return null;
        boolean court = u.getHost().equalsIgnoreCase("youtu.be");
        Matcher m = (court ? COURT : VIDEO).matcher(court || u.getRawQuery() == null ? u.getRawPath() : u.getRawPath() + "?" + u.getRawQuery());
        return m.find() ? m.group(1) : null;
    }
}
