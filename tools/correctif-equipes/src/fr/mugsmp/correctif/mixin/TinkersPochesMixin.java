package fr.mugsmp.correctif.mixin;

import modernmods.modernfoundry.library.modifiers.ModifierEntry;
import modernmods.modernfoundry.library.tools.capability.inventory.InventoryModule;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le contenu des poches d'un outil changeait sans être enregistré sur l'outil. */
@Mixin(InventoryModule.class)
abstract class TinkersPochesMixin {
    @Inject(method = "setStack", at = @At("RETURN"))
    private void mugsmp$enregistrer(IToolStackView outil, ModifierEntry amelioration, int place, ItemStack objet, CallbackInfo ci) {
        var cle = ((InventoryModule) (Object) this).getKey(amelioration.getModifier());
        var donnees = outil.getPersistentData();
        if (donnees.contains(cle, Tag.TAG_LIST)) {
            donnees.put(cle, donnees.get(cle, InventoryModule.GET_COMPOUND_LIST));
        }
    }
}
