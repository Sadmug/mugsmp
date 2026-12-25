package fr.mugsmp.correctif.mixin;

import com.github.L_Ender.cataclysm.entity.projectile.Sandstorm_Projectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Cataclysm a changé la création de ses tempêtes de sable. Ces mods utilisaient l'ancienne : le serveur plantait au lancer. */
@Pseudo
@Mixin(targets = {
    "net.acetheeldritchking.cataclysm_spellbooks.spells.sand.DesertWindsSpell",
    "com.Polarice3.goety_cataclysm.common.entities.ally.undead.desert.WadjetServant$ChargeAttackGoal",
    "dev.xkmc.cataclysm_mux_0327.CataInterfaceImpl_0327"
}, remap = false)
public abstract class TempetesSableMixin {
    @Redirect(method = "*", at = @At(value = "NEW", target = "(Lnet/minecraft/world/entity/LivingEntity;DDDLnet/minecraft/world/level/Level;F)Lcom/github/L_Ender/cataclysm/entity/projectile/Sandstorm_Projectile;"))
    private static Sandstorm_Projectile mugsmp$tempete(LivingEntity lanceur, double x, double y, double z, Level monde, float degats) {
        return new Sandstorm_Projectile(monde, lanceur, new Vec3(x, y, z), degats);
    }
}
