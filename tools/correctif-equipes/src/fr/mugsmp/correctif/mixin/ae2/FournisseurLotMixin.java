package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.KeyCounter;
import com.extendedae_plus.api.crafting.ScaledMolecularAssemblerPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Un lot préparé pour la super matrice pouvait partir chez un assembleur moléculaire, qui prenait les
 * ingrédients de tout le lot et ne fabriquait qu'un objet.
 */
@Pseudo
@Mixin(targets = {"appeng.helpers.patternprovider.PatternProviderLogic", "net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogic"}, remap = false)
public abstract class FournisseurLotMixin {
    @Inject(method = "pushPattern(Lappeng/api/crafting/IPatternDetails;[Lappeng/api/stacks/KeyCounter;)Z", at = @At("HEAD"), cancellable = true)
    private void mugsmp$lotDeMatrice(IPatternDetails modele, KeyCounter[] entrees, CallbackInfoReturnable<Boolean> cir) {
        if (modele instanceof ScaledMolecularAssemblerPattern) cir.setReturnValue(false);
    }
}
