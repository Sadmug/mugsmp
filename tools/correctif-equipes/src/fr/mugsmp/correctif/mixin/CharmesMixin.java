package fr.mugsmp.correctif.mixin;

import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Charms redonnait son effet vingt fois par seconde. Pour l'absorption, le bouclier
 * revenait plein après chaque coup : le porteur était presque invincible. Il revient
 * maintenant une fois par minute. Les autres effets sont renouvelés deux fois
 * par seconde, avant que la vision nocturne ne se mette à clignoter (200 ticks).
 */
@Mixin(targets = "yaboichips.charmsrewrite.common.CharmItem", remap = false)
public abstract class CharmesMixin {
    private static final String MUGSMP$PROCHAIN = "mugsmpCharmeBouclier";
    private static final int MUGSMP$MINUTE = 1200;

    @Shadow
    public Holder<MobEffect> effect;

    @Shadow
    public int length;

    @Shadow
    public int level;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void mugsmp$doser(ItemStack pile, SlotReference place, CallbackInfo retour) {
        LivingEntity porteur = place.entity();
        if (this.effect == null || porteur.level().isClientSide) {
            retour.cancel();
            return;
        }
        if (this.effect.equals(MobEffects.ABSORPTION)) {
            retour.cancel();
            CompoundTag donnees = porteur.getPersistentData();
            long attente = donnees.getLong(MUGSMP$PROCHAIN) - porteur.level().getGameTime();
            if (attente > 0 && attente <= MUGSMP$MINUTE) {
                return;
            }
            donnees.putLong(MUGSMP$PROCHAIN, porteur.level().getGameTime() + MUGSMP$MINUTE);
            porteur.addEffect(new MobEffectInstance(this.effect, MUGSMP$MINUTE, this.level));
            return;
        }
        MobEffectInstance actuel = porteur.getEffect(this.effect);
        if (actuel != null && actuel.getAmplifier() >= this.level
            && (actuel.isInfiniteDuration() || actuel.getDuration() > this.length - 10)) {
            retour.cancel();
        }
    }
}
