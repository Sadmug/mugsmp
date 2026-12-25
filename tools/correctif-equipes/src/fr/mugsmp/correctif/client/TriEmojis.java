package fr.mugsmp.correctif.client;

import com.hrznstudio.emojiful.api.Emoji;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Dit en une seule lecture si un texte peut contenir un emoji. Emojiful essaie sinon
 * chacun de ses 2000 emojis sur chaque texte, dont les milliers de noms d'un /give.
 */
public final class TriEmojis {
    private static final class Noeud {
        final Map<Character, Noeud> suite = new HashMap<>();
        boolean fin;
    }

    private static volatile TriEmojis actuel;

    private final int taille;
    private final Emoji dernier;
    private final Noeud racine = new Noeud();
    /** Noms avec un signe spécial (:+1:) : Emojiful les lit à sa façon, on garde son test. */
    private final List<Pattern> speciaux = new ArrayList<>();

    private TriEmojis(List<Emoji> emojis) {
        taille = emojis.size();
        dernier = taille == 0 ? null : emojis.get(taille - 1);
        for (Emoji emoji : emojis) {
            boolean special = false;
            for (String nom : emoji.strings) special |= !ajouter(nom);
            if (special) speciaux.add(emoji.getRegex());
        }
    }

    private boolean ajouter(String nom) {
        if (nom.isEmpty()) return false;
        for (int i = 0; i < nom.length(); i++) if ("\\+.?[]{}^$".indexOf(nom.charAt(i)) >= 0) return false;
        Noeud n = racine;
        for (int i = 0; i < nom.length(); i++) n = n.suite.computeIfAbsent(plier(nom.charAt(i)), c -> new Noeud());
        n.fin = true;
        return true;
    }

    private static char plier(char c) {
        return Character.toLowerCase(Character.toUpperCase(c));
    }

    private boolean contient(String texte) {
        for (int debut = 0; debut < texte.length(); debut++) {
            Noeud n = racine;
            for (int i = debut; i < texte.length(); i++) {
                n = n.suite.get(plier(texte.charAt(i)));
                if (n == null) break;
                if (n.fin) return true;
            }
        }
        for (Pattern p : speciaux) if (p.matcher(texte).find()) return true;
        return false;
    }

    /** Faux seulement si aucun emoji ne peut s'y trouver. La liste change quand un serveur envoie ses emojis. */
    public static boolean possible(String texte, List<Emoji> emojis) {
        TriEmojis tri = actuel;
        int taille = emojis.size();
        if (tri == null || tri.taille != taille || taille > 0 && tri.dernier != emojis.get(taille - 1)) {
            actuel = tri = new TriEmojis(new ArrayList<>(emojis));
        }
        return tri.contient(texte);
    }
}
