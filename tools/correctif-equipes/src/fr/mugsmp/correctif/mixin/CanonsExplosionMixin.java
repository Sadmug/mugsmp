package fr.mugsmp.correctif.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;
import rbasamoyai.createbigcannons.munitions.big_cannon.smoke_shell.SmokeExplosion;
import rbasamoyai.createbigcannons.munitions.config.components.ExplosionPropertiesComponent;

/**
 * Suite de CanonsReculMixin, pour les obus explosifs. Create Big Cannons sépare maintenant
 * la puissance contre les créatures et contre les blocs. Ses propres obus de ce type
 * font 2,5 fois moins aux blocs : on garde ce rapport.
 */
@Pseudo
@Mixin(targets = {
    "com.dsvv.cbcat.cannon.autocannon.munitions.he.AutocannonHEProjectile",
    "com.dsvv.cbcat.cannon.autocannon.munitions.hei.AutocannonHEIProjectile",
    "com.dsvv.cbcat.cannon.heavy_autocannon.munitions.he_shell.HA_HEProjectile",
    "com.dsvv.cbcat.cannon.heavy_autocannon.munitions.heat_shell.HA_HEATProjectile",
    "com.dsvv.cbcat.cannon.heavy_autocannon.munitions.hef_shell.HA_HEFProjectile",
    "com.dsvv.cbcat.cannon.heavy_autocannon.munitions.smoke_shell.HA_SmokeProjectile"
}, remap = false)
public abstract class CanonsExplosionMixin {
    private static final float MUGSMP$BLOCS = 0.4F;

    @Redirect(method = "detonate", require = 0, at = @At(value = "INVOKE", target = "Lrbasamoyai/createbigcannons/munitions/config/components/ExplosionPropertiesComponent;explosivePower()F"))
    private float mugsmp$puissance(ExplosionPropertiesComponent reglage) {
        return reglage.entityDamagePower();
    }

    @Redirect(method = "detonate", require = 0, at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;DDDFZLnet/minecraft/world/level/Explosion$BlockInteraction;)Lrbasamoyai/createbigcannons/munitions/ShellExplosion;"))
    private ShellExplosion mugsmp$obus(Level monde, Entity source, DamageSource degats, double x, double y, double z, float puissance, boolean feu, Explosion.BlockInteraction blocs) {
        return new ShellExplosion(monde, source, degats, x, y, z, puissance * MUGSMP$BLOCS, puissance, feu, blocs);
    }

    @Redirect(method = "detonate", require = 0, at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;DDDFLnet/minecraft/world/level/Explosion$BlockInteraction;)Lrbasamoyai/createbigcannons/munitions/autocannon/flak/FlakExplosion;"))
    private FlakExplosion mugsmp$eclats(Level monde, Entity source, DamageSource degats, double x, double y, double z, float puissance, Explosion.BlockInteraction blocs) {
        return new FlakExplosion(monde, source, degats, x, y, z, puissance * MUGSMP$BLOCS, puissance, blocs);
    }

    @Redirect(method = "detonate", require = 0, at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Explosion$BlockInteraction;)Lrbasamoyai/createbigcannons/munitions/big_cannon/smoke_shell/SmokeExplosion;"))
    private SmokeExplosion mugsmp$fumee(Level monde, Entity source, double x, double y, double z, float puissance, Explosion.BlockInteraction blocs) {
        return new SmokeExplosion(monde, source, x, y, z, 0.0F, puissance, blocs);
    }
}
