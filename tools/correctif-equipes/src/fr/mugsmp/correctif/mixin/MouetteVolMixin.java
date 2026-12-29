package fr.mugsmp.correctif.mixin;

import com.github.alexthe666.alexsmobs.entity.ai.SeagullAIStealFromPlayers;
import fr.mugsmp.correctif.Mouettes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Une mouette d'Alex's Mobs ne prend dans la barre d'un joueur que de la vraie nourriture. */
@Mixin(SeagullAIStealFromPlayers.class)
abstract class MouetteVolMixin {
    @Inject(method = "isBlacklisted", at = @At("HEAD"), cancellable = true)
    private void mugsmp$vraieNourriture(ItemStack pile, CallbackInfoReturnable<Boolean> cir) {
        if (Mouettes.interdit(pile)) cir.setReturnValue(true);
    }
}
