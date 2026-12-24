package fr.mugsmp.correctif.mixin;

import dev.ithundxr.createnumismatics.content.backend.behaviours.SliderStylePriceBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Un ordinateur peut mettre un prix négatif ou énorme sur un distributeur : le bloc fabrique alors des pièces. */
@Mixin(value = SliderStylePriceBehaviour.class, remap = false)
public class PrixPositifMixin {

	@ModifyVariable(method = "setPrice", at = @At("HEAD"), argsOnly = true)
	private int mugsmp$bornerPrix(int prix) {
		return Math.max(0, Math.min(prix, 100000));
	}
}
