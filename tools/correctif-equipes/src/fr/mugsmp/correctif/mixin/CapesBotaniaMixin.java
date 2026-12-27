package fr.mugsmp.correctif.mixin;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.common.item.equipment.bauble.CloakOfVirtueItem;

/** Un coup que le jeu ignore (moins d'une demi-seconde après un autre) usait quand même la cape de Botania. */
@Mixin(value = CloakOfVirtueItem.class, remap = false)
abstract class CapesBotaniaMixin {
    @Inject(method = "onPlayerDamage", at = @At("HEAD"), cancellable = true)
    private void mugsmp$coupIgnore(Player joueur, DamageSource source, float degats, CallbackInfoReturnable<Float> cir) {
        if (joueur.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)
                && degats <= ((DernierCoupAccessor) joueur).mugsmp$dernierCoup()) cir.setReturnValue(degats);
    }
}
