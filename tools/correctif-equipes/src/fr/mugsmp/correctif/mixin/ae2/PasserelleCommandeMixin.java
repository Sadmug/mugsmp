package fr.mugsmp.correctif.mixin.ae2;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** La passerelle commandait 300 objets et en comptait 500 : la fabrication attendait les 200 autres pour toujours. */
@Pseudo
@Mixin(targets = "com.tom.stockbridge.block.entity.BridgeBehaviour", remap = false)
public abstract class PasserelleCommandeMixin {
    @ModifyExpressionValue(method = "requestItem", at = @At(value = "INVOKE", target = "Lorg/joml/Math;clamp(III)I"))
    private int mugsmp$seulementCeQuiExiste(int demande, @Local(ordinal = 1) int disponible) {
        return Math.min(demande, disponible);
    }
}
