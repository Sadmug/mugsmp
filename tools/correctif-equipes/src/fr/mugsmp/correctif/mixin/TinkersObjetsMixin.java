package fr.mugsmp.correctif.mixin;

import fr.mugsmp.correctif.Registres;
import modernmods.modernfoundry.library.utils.TagUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tinkers enregistrait un objet rangé dans un outil sans remplir la fiche fournie (objet perdu), et sans
 * les registres du monde (erreur dès que l'objet est enchanté).
 */
@Mixin(TagUtil.class)
abstract class TinkersObjetsMixin {
    @Inject(method = "saveItem", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$ecrire(ItemStack objet, CompoundTag fiche, CallbackInfoReturnable<CompoundTag> cir) {
        HolderLookup.Provider registres = Registres.duMonde();
        if (registres == null || objet.isEmpty()) return;
        fiche.merge((CompoundTag) objet.save(registres, new CompoundTag()));
        cir.setReturnValue(fiche);
    }

    @Inject(method = "readItem", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$lire(CompoundTag fiche, CallbackInfoReturnable<ItemStack> cir) {
        HolderLookup.Provider registres = Registres.duMonde();
        if (registres != null) cir.setReturnValue(ItemStack.parseOptional(registres, fiche));
    }
}
