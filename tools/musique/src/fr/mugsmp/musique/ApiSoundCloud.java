package fr.mugsmp.musique;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Les quelques appels à SoundCloud dont on a besoin. */
public final class ApiSoundCloud {
    private static final String API = "https://api-v2.soundcloud.com/";
    private static final int TAILLE_MAX = 16 << 20;

    private ApiSoundCloud() {}

    /** Échec HTTP, avec son code. */
    public static final class Refus extends IOException {
        public final int code;
        Refus(int code) { super("Le site a répondu " + code); this.code = code; }
    }

    public static byte[] octets(String url, Proxy proxy) throws IOException {
        HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection(proxy);
        c.setConnectTimeout(10_000);
        c.setReadTimeout(15_000);
        c.setRequestProperty("User-Agent", "Mozilla/5.0");
        try {
            int code = c.getResponseCode();
            if (code != 200) throw new Refus(code);
            try (var in = c.getInputStream()) {
                byte[] b = in.readNBytes(TAILLE_MAX + 1);
                if (b.length > TAILLE_MAX) throw new IOException("Réponse trop grosse");
                return b;
            }
        } finally {
            c.disconnect();
        }
    }

    static String texte(String url, Proxy proxy) throws IOException {
        return new String(octets(url, proxy), StandardCharsets.UTF_8);
    }

    static String code(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    /** Appel à l'API ; si l'identifiant public a changé, on le relit une fois. */
    private static JsonObject appel(String url, Proxy proxy) throws IOException {
        for (int essai = 0; ; essai++) {
            String id = IdentifiantSoundCloud.lire(proxy);
            try {
                return JsonParser.parseString(texte(url + (url.contains("?") ? "&" : "?") + "client_id=" + id, proxy)).getAsJsonObject();
            } catch (Refus r) {
                if (essai > 0 || (r.code != 401 && r.code != 403)) throw r;
                IdentifiantSoundCloud.oublier(id);
            } catch (IllegalStateException | com.google.gson.JsonParseException e) {
                throw new IOException("Réponse illisible de SoundCloud", e);
            }
        }
    }

    static JsonObject piste(String lien, Proxy proxy) throws IOException {
        JsonObject o;
        try {
            o = appel(API + "resolve?url=" + code(lien), proxy);
        } catch (Refus r) {
            throw r.code == 404 ? new IOException("Ce morceau n'existe pas (ou plus) sur SoundCloud") : r;
        }
        if (!"track".equals(chaine(o, "kind"))) throw new IOException("Ce lien SoundCloud n'est pas un morceau seul");
        return o;
    }

    static List<JsonObject> chercher(String mots, Proxy proxy) throws IOException {
        List<JsonObject> l = new ArrayList<>();
        JsonObject o = appel(API + "search/tracks?limit=20&q=" + code(mots), proxy);
        if (o.has("collection")) for (JsonElement e : o.getAsJsonArray("collection")) if (e.isJsonObject()) l.add(e.getAsJsonObject());
        return l;
    }

    /** L'adresse du flux AAC, ou null : on prend la meilleure qualité lisible et jamais un flux protégé. */
    static String fluxAac(JsonObject piste) {
        if (!piste.has("media") || !piste.get("media").isJsonObject()) return null;
        String choix = null;
        boolean haute = false;
        for (JsonElement e : piste.getAsJsonObject("media").getAsJsonArray("transcodings")) {
            JsonObject t = e.getAsJsonObject(), f = t.getAsJsonObject("format");
            if (!"hls".equals(chaine(f, "protocol")) || !chaine(f, "mime_type").contains("mp4a.40.2")) continue;
            boolean h = chaine(t, "preset").contains("160");
            if (choix == null || (h && !haute)) { choix = chaine(t, "url"); haute = h; }
        }
        return choix;
    }

    /** Les adresses des morceaux du flux ; la première est l'en-tête. */
    static List<String> segments(JsonObject piste, Proxy proxy) throws IOException {
        String flux = fluxAac(piste);
        if (flux == null) throw new IOException("SoundCloud ne permet pas de lire ce morceau");
        String jeton = chaine(piste, "track_authorization");
        String liste = chaine(appel(flux + (jeton.isEmpty() ? "" : "?track_authorization=" + code(jeton)), proxy), "url");
        URI base = URI.create(liste);
        List<String> l = new ArrayList<>();
        for (String s : texte(liste, proxy).split("\\R")) {
            if (s.startsWith("#EXT-X-KEY")) throw new IOException("Ce morceau est protégé");
            if (s.startsWith("#EXT-X-MAP:")) {
                int a = s.indexOf("URI=\"") + 5;
                l.add(0, base.resolve(s.substring(a, s.indexOf('"', a))).toString());
            } else if (!s.isBlank() && !s.startsWith("#")) l.add(base.resolve(s.trim()).toString());
        }
        if (l.size() < 2) throw new IOException("Flux SoundCloud vide");
        return l;
    }

    static String chaine(JsonObject o, String nom) {
        JsonElement e = o == null ? null : o.get(nom);
        return e == null || !e.isJsonPrimitive() ? "" : e.getAsString();
    }

    static long nombre(JsonObject o, String nom) {
        JsonElement e = o.get(nom);
        return e == null || !e.isJsonPrimitive() ? 0 : e.getAsLong();
    }
}
