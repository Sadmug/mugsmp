package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import sebastrn.applieddelight.menu.MECookingPotMenu;

/**
 * La marmite ME ouverte comparait deux fois par seconde tous les objets du réseau entre eux, puis à chaque recette.
 * Seuls les objets qui entrent dans une recette de marmite sont comparés ; les quantités affichées sont les mêmes.
 */
@Pseudo
@Mixin(targets = "sebastrn.applieddelight.blockentity.MECookingPotBlockEntity", remap = false)
public abstract class MarmiteMixin {
    @Unique private Set<Item> mugsmp$ingredients;
    @Unique private long mugsmp$relire;

    @WrapOperation(method = "computeMaxCraftable", at = @At(value = "INVOKE", target = "Lappeng/api/storage/MEStorage;getAvailableStacks()Lappeng/api/stacks/KeyCounter;", ordinal = 0))
    private KeyCounter mugsmp$seulementLesIngredients(MEStorage stockage, Operation<KeyCounter> original) {
        KeyCounter tout = original.call(stockage);
        Level monde = ((BlockEntity) (Object) this).getLevel();
        if (monde == null) return tout;
        if (mugsmp$ingredients == null || monde.getGameTime() >= mugsmp$relire) {
            Set<Item> objets = new HashSet<>();
            for (var recette : MECookingPotMenu.sortedRecipes(monde)) {
                for (Ingredient ingredient : recette.value().getIngredients()) {
                    if (ingredient.isCustom()) return tout;
                    for (ItemStack objet : ingredient.getItems()) objets.add(objet.getItem());
                }
            }
            mugsmp$ingredients = objets;
            mugsmp$relire = monde.getGameTime() + 200;
        }
        KeyCounter utiles = new KeyCounter();
        for (var e : tout) {
            if (e.getKey() instanceof AEItemKey objet && mugsmp$ingredients.contains(objet.getItem())) utiles.add(objet, e.getLongValue());
        }
        return utiles;
    }
}
