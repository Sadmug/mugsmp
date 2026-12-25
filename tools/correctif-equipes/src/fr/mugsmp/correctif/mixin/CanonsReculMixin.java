package fr.mugsmp.correctif.mixin;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;

/** L'extension de Create Big Cannons date d'avant la version 5.11.7 : chaque tir de ces quatre canons plantait le serveur. */
@Pseudo
@Mixin(targets = {
    "com.dsvv.cbcat.cannon.heavy_autocannon.contraption.MountedHeavyAutocannonContraption",
    "com.dsvv.cbcat.cannon.twin_autocannon.contraption.MountedTwinAutocannonContraption",
    "com.dsvv.cbcat.cannon.rocketpod.contraption.MountedRocketPodContraption",
    "com.dsvv.cbcat.cannon.medium_rocketpod.contraption.MountedMediumRocketRailContraption"
}, remap = false)
public abstract class CanonsReculMixin {
    @Redirect(method = "fireShot", at = @At(value = "INVOKE", target = "Lrbasamoyai/createbigcannons/cannon_control/ControlPitchContraption;onRecoil(Lnet/minecraft/world/phys/Vec3;Lcom/simibubi/create/content/contraptions/AbstractContraptionEntity;)V"))
    private void mugsmp$recul(ControlPitchContraption affut, Vec3 recul, AbstractContraptionEntity canon) {
        affut.onRecoil(recul, canon.position(), canon);
    }
}
