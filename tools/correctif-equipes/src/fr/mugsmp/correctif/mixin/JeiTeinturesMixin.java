package fr.mugsmp.correctif.mixin;

import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** JEI relit tous les objets du jeu à chaque fois qu'il lui faut la liste des teintures. On la garde : elle ne change pas pendant la partie. */
@Pseudo
@Mixin(targets = "mezz.jei.neoforge.platform.RecipeHelper", remap = false)
public abstract class JeiTeinturesMixin {
    @Unique
    private static Ingredient mugsmp$teintures;

    @Inject(method = "getFireworkDyes", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$relire(CallbackInfoReturnable<Ingredient> retour) {
        if (mugsmp$teintures != null) retour.setReturnValue(mugsmp$teintures);
    }

    @Inject(method = "getFireworkDyes", at = @At("RETURN"))
    private static void mugsmp$garder(CallbackInfoReturnable<Ingredient> retour) {
        mugsmp$teintures = retour.getReturnValue();
    }
}
