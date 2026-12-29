package fr.mugsmp.correctif.mixin;

import com.github.alexthe666.alexsmobs.entity.EntitySeagull;
import fr.mugsmp.correctif.Mouettes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Même règle pour ce qu'une mouette ramasse au sol. */
@Mixin(EntitySeagull.class)
abstract class MouetteRamassageMixin {
    @Inject(method = "canTargetItem", at = @At("HEAD"), cancellable = true)
    private void mugsmp$vraieNourriture(ItemStack pile, CallbackInfoReturnable<Boolean> cir) {
        if (Mouettes.interdit(pile)) cir.setReturnValue(false);
    }
}
