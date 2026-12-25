package fr.mugsmp.musique;

import java.io.IOException;
import java.net.Proxy;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** YouTube ne donne que le titre ; on retrouve le même morceau sur SoundCloud. */
public final class Correspondance {
    public record Morceau(String lien, String artiste, String titre) {}

    private static final Map<String, Morceau> CONNUS = new ConcurrentHashMap<>();
    private static final Pattern PARENTHESES = Pattern.compile("[(\\[{【（][^)\\]}】）]*[)\\]}】）]");
    private static final Pattern HABILLAGE = Pattern.compile("(?iu)\\b(official|officiel|video|vid[eé]o|clip|audio|lyrics?|paroles|visuali[sz]er|mv|m/v|hd|hq|4k|remaster(ed)?|exclu|prod|soundtrack|ost)\\b");
    private static final Pattern FIN = Pattern.compile("(?iu)\\s*[-|]?\\s*\\b(official|clip officiel|official (music |lyric )?video|music video|lyrics?|audio)\\s*$");
    /** Mots qui désignent une autre version que l'originale. */
    private static final Set<String> VERSIONS = Set.of("remix", "rmx", "vs", "cover", "slowed", "reverb", "nightcore", "instrumental", "inst", "karaoke",
            "live", "sped", "speed", "edit", "bootleg", "flip", "extended", "mashup", "piano", "pianoforte", "8d", "loop", "phonk", "orchestral",
            "acoustic", "acoustique", "remake", "slow", "hour", "hours", "heure", "medley", "mix", "arrangement", "guitar", "hardstyle", "version", "ver", "concert", "reaction", "tutorial", "snippet", "preview", "teaser", "type", "beat");
    private static final Pattern DUREE = Pattern.compile("\"(lengthSeconds|approxDurationMs)\":\"(\\d{1,9})\"");
    private static final Set<String> VIDES = Set.of("the", "a", "an", "of", "and", "feat", "ft", "featuring", "le", "la", "les", "de", "du", "des", "et", "x", "vevo", "topic", "official");

    private Correspondance() {}

    public static Morceau trouver(String url, Proxy proxy) throws IOException {
        String id = LienYoutube.video(url);
        if (id == null) throw new IOException("Il faut le lien d'une seule vidéo YouTube, pas d'une playlist ou d'une chaîne");
        Morceau m = CONNUS.get(id);
        if (m != null) return m;
        JsonObject o;
        try {
            o = JsonParser.parseString(ApiSoundCloud.texte("https://www.youtube.com/oembed?format=json&url="
                    + ApiSoundCloud.code("https://www.youtube.com/watch?v=" + id), proxy)).getAsJsonObject();
        } catch (ApiSoundCloud.Refus r) {
            throw new IOException("Vidéo YouTube introuvable ou privée", r);
        } catch (IllegalStateException | com.google.gson.JsonParseException e) {
            throw new IOException("Réponse illisible de YouTube", e);
        }
        String[] n = nettoyer(ApiSoundCloud.chaine(o, "author_name"), ApiSoundCloud.chaine(o, "title"));
        m = choisir(n[0], n[1], duree(id, proxy), proxy);
        if (CONNUS.size() > 500) CONNUS.clear();
        CONNUS.put(id, m);
        return m;
    }

    /** Durée de la vidéo en secondes, ou 0 si YouTube ne la donne pas. */
    static long duree(String id, Proxy proxy) {
        try {
            var r = DUREE.matcher(ApiSoundCloud.texte("https://www.youtube.com/watch?v=" + id, proxy));
            return r.find() ? Long.parseLong(r.group(2)) / (r.group(1).equals("lengthSeconds") ? 1 : 1000) : 0;
        } catch (IOException e) {
            return 0;
        }
    }

    /** « PNL - Au DD [Clip Officiel] » devient {PNL, Au DD}. */
    static String[] nettoyer(String chaine, String titre) {
        String t = PARENTHESES.matcher(titre).replaceAll(r -> HABILLAGE.matcher(r.group()).find() ? " " : java.util.regex.Matcher.quoteReplacement(r.group()));
        t = t.replaceAll("[『』「」\"“”«»]", " ").replaceAll("(^|\\s)#\\S+", " ").replaceAll("\\s+", " ").trim();
        t = FIN.matcher(t).replaceAll("").replaceAll("\\s+", " ").trim();
        if (t.isEmpty()) t = titre.trim();
        String a = chaine.replaceAll("(?i)\\s*-\\s*topic$|vevo$|\\s+official$", "").trim();
        String[] p = t.split("\\s+[-–—|]\\s+|:\\s+", 3);
        return p.length >= 2 && !p[0].isBlank() && !p[1].isBlank() ? new String[] {p[0].trim(), p[1].trim()} : new String[] {a, sansArtiste(a, t)};
    }

    /** « Aqua Timez MASK » publié par Aqua Timez devient « MASK ». */
    private static String sansArtiste(String artiste, String titre) {
        return !artiste.isEmpty() && titre.length() > artiste.length() + 1
                && titre.regionMatches(true, 0, artiste + " ", 0, artiste.length() + 1) ? titre.substring(artiste.length() + 1).trim() : titre;
    }

    static Set<String> mots(String s) {
        String n = Normalizer.normalize(s, Normalizer.Form.NFKD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).replaceAll("['’]", "");
        Set<String> l = new LinkedHashSet<>(Arrays.asList(n.split("[^\\p{L}\\p{N}]+")));
        l.remove("");
        return l;
    }

    private static Set<String> utiles(String s) {
        Set<String> l = mots(s), u = new LinkedHashSet<>(l);
        u.removeAll(VIDES);
        return u.isEmpty() ? l : u;
    }

    private static double part(Set<String> voulus, Set<String> dedans) {
        return voulus.isEmpty() ? 1 : voulus.stream().filter(dedans::contains).count() / (double) voulus.size();
    }

    static Morceau choisir(String artiste, String titre, long duree, Proxy proxy) throws IOException {
        List<JsonObject> l = ApiSoundCloud.chercher(artiste + " " + titre, proxy);
        JsonObject mieux = null;
        double max = 0;
        boolean extrait = false;
        for (JsonObject p : l) {
            double s = note(artiste, titre, p);
            if (s <= 0) continue;
            long ecart = Math.abs(ApiSoundCloud.nombre(p, "full_duration") / 1000 - duree);
            if (duree > 0) {
                // Un clip a souvent une intro ou une fin en plus ; au-delà, c'est une autre version.
                if (ecart > (enTrop(artiste, titre, p) >= 3 ? 8 : Math.max(15, duree / 5))) continue;
                s -= 2 * ecart;
            }
            String regle = ApiSoundCloud.chaine(p, "policy");
            if (regle.equals("SNIP")) { extrait = true; continue; }
            if (regle.equals("BLOCK") || ApiSoundCloud.fluxAac(p) == null) continue;
            if (s > max) { max = s; mieux = p; }
        }
        if (mieux == null) throw new IOException(extrait
                ? "SoundCloud ne donne qu'un extrait de 30 s de ce morceau : essaie un autre lien"
                : "Morceau introuvable sur SoundCloud : essaie un autre lien");
        return new Morceau(ApiSoundCloud.chaine(mieux, "permalink_url"), artiste, titre);
    }

    /** Mots du titre SoundCloud qu'on n'a pas demandés. */
    private static long enTrop(String artiste, String titre, JsonObject p) {
        Set<String> demande = mots(artiste + " " + titre);
        return mots(ApiSoundCloud.chaine(p, "title")).stream().filter(m -> !demande.contains(m) && !VIDES.contains(m)).count();
    }

    /** Zéro si ce n'est pas le même morceau ; sinon, plus c'est haut, mieux c'est. */
    static double note(String artiste, String titre, JsonObject p) {
        String nom = ApiSoundCloud.chaine(p, "title");
        JsonObject u = p.has("user") && p.get("user").isJsonObject() ? p.getAsJsonObject("user") : new JsonObject();
        JsonObject e = p.has("publisher_metadata") && p.get("publisher_metadata").isJsonObject() ? p.getAsJsonObject("publisher_metadata") : new JsonObject();
        String compte = ApiSoundCloud.chaine(u, "username");
        Set<String> mt = utiles(titre), ma = utiles(artiste), dansNom = mots(nom), tout = mots(nom + " " + compte + " " + ApiSoundCloud.chaine(e, "artist"));
        double t = part(mt, dansNom), a = part(ma, tout);
        if (t < 0.75 || a < 0.5) return 0;
        Set<String> demande = mots(artiste + " " + titre);
        for (String v : VERSIONS) if (dansNom.contains(v) != demande.contains(v) && (dansNom.contains(v) || !Set.of("version", "ver", "mix", "type", "beat", "hour", "hours", "live").contains(v))) return 0;
        // « (Doomer Wave) », « (Valmer Edit) » : une parenthèse inconnue annonce presque toujours une autre version.
        var r = PARENTHESES.matcher(nom);
        while (r.find()) {
            if (HABILLAGE.matcher(r.group()).find()) continue;
            Set<String> m = utiles(r.group());
            m.removeIf(x -> demande.contains(x) || x.matches("\\d+") || mots(compte).contains(x));
            if (!m.isEmpty() && !mots(r.group()).stream().anyMatch(x -> x.equals("feat") || x.equals("ft"))) return 0;
        }
        double s = 100 * t + 60 * a - Math.min(40, 6 * enTrop(artiste, titre, p)) + 3 * Math.log10(1 + ApiSoundCloud.nombre(p, "playback_count"));
        if (part(ma, mots(compte)) >= 1) s += 25;
        if (u.has("verified") && u.get("verified").getAsBoolean()) s += 10;
        return s;
    }
}
