package fr.mugsmp.correctif.mixin.ae2;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** L'accepteur cinétique continuait de donner son énergie sur un réseau en surcharge, donc à l'arrêt. */
@Pseudo
@Mixin(targets = "com.loliball.appliedcreate.energy.KineticEnergyAcceptorBlockEntity", remap = false)
public abstract class AccepteurCinetiqueMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD", target = "Lcom/loliball/appliedcreate/energy/KineticEnergyAcceptorBlockEntity;speed:F"))
    private float mugsmp$rienEnSurcharge(float vitesse) {
        return ((KineticBlockEntity) (Object) this).isOverStressed() ? 0 : vitesse;
    }
}
