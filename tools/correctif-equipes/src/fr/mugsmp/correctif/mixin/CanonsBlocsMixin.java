package fr.mugsmp.correctif.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rbasamoyai.createbigcannons.base.PartialBlockDamageManager;

/** Suite de CanonsReculMixin : un projectile qui touchait un bloc plantait aussi le serveur. */
@Pseudo
@Mixin(targets = {
    "com.dsvv.cbcat.cannon.heavy_autocannon.munitions.AbstractHeavyAutocannonProjectile",
    "com.dsvv.cbcat.cannon.rocketpod.munitions.AbstractRocket",
    "com.dsvv.cbcat.cannon.medium_rocketpod.munitions.AbstractMediumRocket"
}, remap = false)
public abstract class CanonsBlocsMixin {
    @Redirect(method = "calculateBlockPenetration", at = @At(value = "INVOKE", target = "Lrbasamoyai/createbigcannons/base/PartialBlockDamageManager;damageBlock(Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;)Z"))
    private boolean mugsmp$abimer(PartialBlockDamageManager degats, BlockPos place, int force, BlockState bloc, Level monde) {
        return degats.damageBlock(place, (float) force, bloc, monde);
    }
}
