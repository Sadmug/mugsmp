package fr.mugsmp.correctif.mixin;

import java.util.UUID;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.common.item.FlowerPouchItem;
import velrondevs.botania.common.item.PetalPouchItem;
import velrondevs.botania.common.item.RunePouchItem;

/**
 * Les sacoches de Botania reprenaient aussitôt les fleurs, pétales et runes jetés : impossible de les lancer dans
 * l'apothicaire. Elles attendent maintenant le même délai que l'inventaire, et laissent les objets réservés à un autre.
 */
@Mixin(value = {FlowerPouchItem.class, PetalPouchItem.class, RunePouchItem.class}, remap = false)
abstract class SacochesBotaniaMixin {
    @Inject(method = "onPickupItem", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$attendre(ItemEntity objet, Player joueur, CallbackInfoReturnable<Boolean> cir) {
        UUID reserve = objet.getTarget();
        if (objet.hasPickUpDelay() || reserve != null && !reserve.equals(joueur.getUUID())) cir.setReturnValue(false);
    }
}
