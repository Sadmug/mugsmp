package fr.mugsmp.correctif.mixin;

import de.maxhenkel.gravestone.blocks.GraveStoneBlock;
import de.maxhenkel.gravestone.corelib.death.Death;
import fr.mugsmp.correctif.Accessoires;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** La tombe rangeait les accessoires dans l'inventaire. Ils retournent sur leur propriétaire. */
@Mixin(GraveStoneBlock.class)
abstract class TombeAccessoiresMixin {
    @Inject(method = "fillPlayerInventory", at = @At("HEAD"))
    private void mugsmp$rhabiller(Player joueur, Death mort, CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
        if (!joueur.level().isClientSide && joueur.getUUID().equals(mort.getPlayerUUID())) {
            Accessoires.depuisTombe(joueur, mort.getAdditionalItems());
        }
    }
}
