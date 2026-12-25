package fr.mugsmp.correctif;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

/** Compte les recettes dont tous les ingrédients sont vraiment arrivés. */
public final class ColisComplets {
    private ColisComplets() {
    }

    /**
     * Retire du stock un exemplaire de chaque ingrédient par recette complète.
     * Une recette incomplète rend ce qu'elle avait pris.
     */
    public static <T> int compter(int voulu, List<T> ingredients, ToIntFunction<T> stock, ObjIntConsumer<T> ajouter) {
        if (ingredients.isEmpty()) {
            return 0;
        }
        for (int fait = 0; fait < voulu; fait++) {
            List<T> pris = new ArrayList<>();
            for (T ingredient : ingredients) {
                if (stock.applyAsInt(ingredient) <= 0) {
                    pris.forEach(rendu -> ajouter.accept(rendu, 1));
                    return fait;
                }
                ajouter.accept(ingredient, -1);
                pris.add(ingredient);
            }
        }
        return Math.max(0, voulu);
    }
}
