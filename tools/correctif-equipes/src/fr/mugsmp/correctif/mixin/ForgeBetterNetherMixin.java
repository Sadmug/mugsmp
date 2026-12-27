package fr.mugsmp.correctif.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.betterx.betternether.blockentities.ChangebleCookTime;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * La forge de BetterNether cuit deux fois plus vite et use son combustible deux fois plus vite.
 * FastFurnace répond avant elle pour la durée de cuisson : il ne restait que l'usure doublée.
 */
@Mixin(AbstractFurnaceBlockEntity.class)
abstract class ForgeBetterNetherMixin {
    @Shadow @Final private RecipeType<? extends AbstractCookingRecipe> recipeType;

    @WrapMethod(method = "getTotalCookTime")
    private static int mugsmp$dureeForge(Level monde, AbstractFurnaceBlockEntity four, Operation<Integer> suite) {
        if (!(four instanceof ChangebleCookTime forge)) return suite.call(monde, four);
        RecipeType<? extends AbstractCookingRecipe> genre = ((ForgeBetterNetherMixin) (Object) four).recipeType;
        // Repartir de la recette, pour ne jamais diviser deux fois.
        int duree = monde.getRecipeManager().getRecipeFor(genre, new SingleRecipeInput(four.getItem(0)), monde)
                .map(recette -> recette.value().getCookingTime()).orElse(200);
        return forge.changeCookTime(duree);
    }
}
