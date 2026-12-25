package fr.mugsmp.correctif.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Recherche par nom et par identifiant, sans les infobulles. Sert le temps que la recherche complète soit prête. */
public final class RechercheRapide implements SearchTree<ItemStack> {
    private record Ligne(ItemStack pile, String nom, String mod, String chemin) {}

    private final List<ItemStack> piles;
    private List<Ligne> lignes;

    public RechercheRapide(List<ItemStack> piles) {
        this.piles = piles;
    }

    @Override
    public List<ItemStack> search(String recherche) {
        if (lignes == null) {
            lignes = new ArrayList<>(piles.size());
            for (ItemStack pile : piles) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(pile.getItem());
                String nom;
                try {
                    nom = pile.getHoverName().getString().toLowerCase(Locale.ROOT);
                } catch (RuntimeException nomIllisible) {
                    nom = "";
                }
                lignes.add(new Ligne(pile, nom, id.getNamespace(), id.getPath()));
            }
        }
        // Comme le jeu : « create:roue » cherche « roue » dans le mod create.
        int deuxPoints = recherche.indexOf(':');
        String mod = deuxPoints < 0 ? "" : recherche.substring(0, deuxPoints).trim();
        String mot = recherche.substring(deuxPoints + 1).trim();
        List<ItemStack> trouves = new ArrayList<>();
        for (Ligne l : lignes) {
            if (l.mod.contains(mod) && (l.nom.contains(mot) || l.chemin.contains(mot))) trouves.add(l.pile);
        }
        return trouves;
    }
}
