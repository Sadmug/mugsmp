package fr.mugsmp.correctif.mixin;

import java.util.List;
import quek.undergarden.recipe.InfuserConversionRecipe;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "quek.undergarden.compat.jei.UGJEIPlugin", remap = false)
public abstract class UndergardenJeiMixin {
    // Le type Minecraft inclut ItemInfusingRecipe mais cette catégorie JEI
    // ne sait afficher que les conversions. Ne pas modifier le RecipeManager.
    @ModifyArg(method = "registerRecipes", index = 1, require = 0,
        at = @At(value = "INVOKE", target = "Lmezz/jei/api/registration/IRecipeRegistration;addRecipes(Lmezz/jei/api/recipe/RecipeType;Ljava/util/List;)V"))
    private List<?> mugsmp$conversions(List<?> recettes) {
        return recettes.stream().filter(InfuserConversionRecipe.class::isInstance).toList();
    }
}
