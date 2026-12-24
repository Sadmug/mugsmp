package fr.mugsmp.correctif.mixin;

import dev.ithundxr.createnumismatics.content.bank.BankMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Maj + clic à la banque avec un sac plein détruisait les pièces qui n'entraient pas : on refuse le retrait. */
@Mixin(value = BankMenu.class, remap = false)
public abstract class BanqueSacPleinMixin {
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void mugsmp$sacPlein(Player joueur, int case_, CallbackInfoReturnable<ItemStack> retour) {
        if (case_ <= BankMenu.CARD_SLOT_INDEX && joueur.getInventory().getFreeSlot() < 0) retour.setReturnValue(ItemStack.EMPTY);
    }
}
