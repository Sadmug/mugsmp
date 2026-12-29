package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.networking.IGrid;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Chaque seconde et pour chaque joueur portant un terminal sans fil, tout le réseau était recompté pour
 * afficher les quantités dans JEI. AE2 tient déjà ce compte à jour : toutes les trois secondes suffisent.
 */
@Pseudo
@Mixin(targets = "com.extendedae_plus.server.JeiSyncManager", remap = false)
public abstract class SuiviTerminalMixin {
    @WrapOperation(method = "onPlayerTick", at = @At(value = "INVOKE", target = "Lappeng/api/storage/MEStorage;getAvailableStacks()Lappeng/api/stacks/KeyCounter;"))
    private static KeyCounter mugsmp$compteEnCache(MEStorage stockage, Operation<KeyCounter> original, @Local IGrid reseau) {
        return reseau.getStorageService().getCachedInventory();
    }

    @ModifyConstant(method = "onPlayerTick", constant = @Constant(intValue = 20))
    private static int mugsmp$intervalle(int ticks) {
        return 60;
    }
}
