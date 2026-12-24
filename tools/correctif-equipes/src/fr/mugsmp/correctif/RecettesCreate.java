package fr.mugsmp.correctif;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Convertit les anciens formats des addons avant que KubeJS lise les étapes. */
public final class RecettesCreate {
    private RecettesCreate() {}

    public static void convertir(JsonObject recette) {
        if (!recette.has("type") || !recette.get("type").isJsonPrimitive()
                || !recette.get("type").getAsString().startsWith("create:")) return;
        if (recette.has("sequence") && recette.get("sequence").isJsonArray()) {
            for (JsonElement etape : recette.getAsJsonArray("sequence")) {
                if (etape.isJsonObject()) convertir(etape.getAsJsonObject());
            }
        }
        if (recette.has("ingredients") && recette.get("ingredients").isJsonArray()) {
            for (JsonElement element : recette.getAsJsonArray("ingredients")) {
                if (!element.isJsonObject()) continue;
                JsonObject f = element.getAsJsonObject();
                if (!f.has("amount") || !f.has("type") || !f.get("type").isJsonPrimitive()) continue;
                String type = f.get("type").getAsString();
                if (type.equals("fluid_stack") && f.has("fluid")) {
                    f.addProperty("type", "neoforge:single");
                } else if (type.equals("fluid_tag") && f.has("fluid_tag") && !f.has("tag")) {
                    f.addProperty("type", "neoforge:tag");
                    f.add("tag", f.remove("fluid_tag"));
                }
            }
        }
        if (recette.has("results") && recette.get("results").isJsonArray()) {
            for (JsonElement element : recette.getAsJsonArray("results")) {
                if (!element.isJsonObject()) continue;
                JsonObject sortie = element.getAsJsonObject();
                if (sortie.has("id") || !sortie.has("item") || !sortie.get("item").isJsonObject()) continue;
                JsonObject item = sortie.getAsJsonObject("item");
                if (!item.has("id") || item.keySet().stream().anyMatch(sortie::has)) continue;
                sortie.remove("item");
                item.entrySet().forEach(e -> sortie.add(e.getKey(), e.getValue()));
            }
        }
    }
}
