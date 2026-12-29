package fr.mugsmp.correctif.mixin;

import fr.mugsmp.correctif.Surprises;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Chance Cubes tirait parmi tous les objets et liquides du jeu, objets du mode créatif et métaux fondus compris. */
@Pseudo
@Mixin(targets = "chanceCubes.util.RewardsUtil", remap = false)
public abstract class CubesSurprisesMixin {
    @Inject(method = "getRandomItem", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$objet(CallbackInfoReturnable<Item> retour) {
        retour.setReturnValue(Surprises.objet());
    }

    @Inject(method = "getRandomFluid", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$liquide(boolean sources, CallbackInfoReturnable<Fluid> retour) {
        retour.setReturnValue(Surprises.liquide());
    }
}
