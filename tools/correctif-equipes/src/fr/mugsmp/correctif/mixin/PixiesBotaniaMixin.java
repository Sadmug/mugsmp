package fr.mugsmp.correctif.mixin;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import velrondevs.botania.common.handler.PixieHandler;

/** Même défaut pour les pixies de l'élémentium : au milieu d'un groupe, chaque coup ignoré pouvait en créer une. */
@Mixin(value = PixieHandler.class, remap = false)
abstract class PixiesBotaniaMixin {
    @Inject(method = "onDamageTaken", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$coupIgnore(Player joueur, DamageSource source, CallbackInfo ci) {
        if (joueur.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) ci.cancel();
    }
}
