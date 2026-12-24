package fr.mugsmp.correctif;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/** Compatibilité de lecture avec les exports installés, sans toucher aux JAR des mods. */
public final class VecteursGecko {
    private VecteursGecko() {}

    public static void corriger(String nom, JsonObject animation) {
        if (!animation.has("bones") || !animation.get("bones").isJsonObject()) return;
        JsonObject os = animation.getAsJsonObject("bones");
        switch (nom) {
            case "sit" -> {
                // Baby snail : un nom d'interpolation à la place des coordonnées.
                if (!os.has("body_2") || !os.has("left_eye") || !os.has("right_eye")) return;
                for (String partie : new String[]{"body", "body_2", "left_eye", "right_eye"}) {
                    for (String canal : new String[]{"rotation", "position", "scale"}) {
                        JsonArray v = vecteur(os, partie, canal);
                        if (v == null) continue;
                        for (int i = 0; i < v.size(); i++) {
                            if ("easeInOutSine".equals(texte(v.get(i)))) {
                                v.set(i, new JsonPrimitive(canal.equals("scale") ? 1 : 0));
                            }
                        }
                    }
                }
            }
            case "attack_single" -> {
                for (String partie : new String[]{"tuft1", "tuft2", "tuft3"}) {
                    remplacer(vecteur(os, partie, "rotation", "0.6"), 0);
                }
            }
            case "supernova" -> {
                for (String partie : new String[]{"leftRing", "rightRing"}) {
                    remplacer(vecteur(os, partie, "rotation", "0.625"), 1);
                    remplacer(vecteur(os, partie, "rotation", "1.4583"), 1);
                }
            }
        }
    }

    private static String texte(JsonElement e) {
        return e.isJsonPrimitive() && e.getAsJsonPrimitive().isString() ? e.getAsString() : "";
    }

    private static JsonArray vecteur(JsonObject objet, String... chemin) {
        for (String cle : chemin) {
            if (!objet.has(cle) || !objet.get(cle).isJsonObject()) return null;
            objet = objet.getAsJsonObject(cle);
        }
        return objet.has("vector") && objet.get("vector").isJsonArray() ? objet.getAsJsonArray("vector") : null;
    }

    private static void remplacer(JsonArray v, int axe) {
        if (v == null || v.size() <= axe) return;
        String s = texte(v.get(axe));
        if (s.contains("NaN")) v.set(axe, new JsonPrimitive(s.replaceAll("\\bNaN\\b", "0")));
    }
}
