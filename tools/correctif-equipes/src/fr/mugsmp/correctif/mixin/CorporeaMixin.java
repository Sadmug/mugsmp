package fr.mugsmp.correctif.mixin;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import velrondevs.botania.common.entity.CorporeaSparkEntity;

/**
 * Une étincelle Corporea posée sur une machine qui refuse de rendre un objet (un emballeur de Create en marche, par
 * exemple) recevait une pile vide et tentait d'en dessiner les particules : le serveur s'arrêtait.
 */
@Mixin(value = CorporeaSparkEntity.class, remap = false)
abstract class CorporeaMixin {
    @Inject(method = "onItemExtracted", at = @At("HEAD"), cancellable = true)
    private void mugsmp$sansPileVide(ItemStack pile, CallbackInfo ci) {
        if (pile.isEmpty()) ci.cancel();
    }

    @ModifyVariable(method = "onItemsRequested", at = @At("HEAD"), argsOnly = true)
    private List<ItemStack> mugsmp$sansPilesVides(List<ItemStack> piles) {
        return piles.stream().filter(pile -> !pile.isEmpty()).toList();
    }
}
