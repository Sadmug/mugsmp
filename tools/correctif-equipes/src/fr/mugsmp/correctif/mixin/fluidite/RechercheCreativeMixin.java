package fr.mugsmp.correctif.mixin.fluidite;

import fr.mugsmp.correctif.client.RechercheRapide;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * La recherche du menu créatif lit l'infobulle de tous les objets dans un autre fil, mais le
 * jeu se fige pour l'attendre. En attendant, on cherche par nom ; la lettre suivante prend la recherche complète.
 * Si une infobulle plante, on garde la recherche par nom au lieu de fermer le jeu.
 */
@Mixin(SessionSearchTrees.class)
public abstract class RechercheCreativeMixin {
    @Shadow
    private CompletableFuture<SearchTree<ItemStack>> creativeByNameSearch;

    @Shadow
    private CompletableFuture<SearchTree<RecipeCollection>> recipeSearch;

    @Unique
    private RechercheRapide mugsmp$rapide;

    @Inject(method = "updateCreativeTooltips", at = @At("HEAD"))
    private void mugsmp$nouvelleListe(HolderLookup.Provider registres, List<ItemStack> piles, CallbackInfo ci) {
        mugsmp$rapide = new RechercheRapide(piles);
    }

    @Inject(method = "creativeNameSearch", at = @At("HEAD"), cancellable = true)
    private void mugsmp$sansAttendre(CallbackInfoReturnable<SearchTree<ItemStack>> cir) {
        boolean ratee = creativeByNameSearch.isCompletedExceptionally();
        if (ratee && mugsmp$rapide == null) {
            mugsmp$rapide = new RechercheRapide(List.copyOf(CreativeModeTabs.searchTab().getDisplayItems()));
        }
        if (mugsmp$rapide == null) return;
        if (ratee || !creativeByNameSearch.isDone()) {
            cir.setReturnValue(mugsmp$rapide);
        } else {
            mugsmp$rapide = null;
        }
    }

    /** Livre de recettes : si une infobulle a planté, la recherche ne trouve rien, mais le jeu continue. */
    @Inject(method = "recipes", at = @At("HEAD"), cancellable = true)
    private void mugsmp$recettesRatees(CallbackInfoReturnable<SearchTree<RecipeCollection>> cir) {
        if (recipeSearch.isCompletedExceptionally()) cir.setReturnValue(SearchTree.empty());
    }
}
