package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import com.extendedae_plus.api.crafting.IManualCraftingState;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Une fabrication lancée avec des objets manquants les oubliait au redémarrage et restait bloquée. */
@Pseudo
@Mixin(targets = "appeng.crafting.execution.CraftingCpuLogic", remap = false)
public abstract class CommandeForceeMixin {
    @Inject(method = "writeToNBT(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At("TAIL"))
    private void mugsmp$ecrireAttente(CompoundTag tag, HolderLookup.Provider registres, CallbackInfo ci) {
        if (!((Object) this instanceof IManualCraftingState etat)) return;
        ListTag liste = new ListTag();
        for (Object o : etat.eap$getManualWaitingSnapshot().entrySet()) {
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            CompoundTag objet = ((AEKey) e.getKey()).toTagGeneric(registres);
            objet.putLong("#", (Long) e.getValue());
            liste.add(objet);
        }
        if (!liste.isEmpty()) tag.put("mugsmp_attente", liste);
    }

    @Inject(method = "readFromNBT(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At("TAIL"))
    private void mugsmp$lireAttente(CompoundTag tag, HolderLookup.Provider registres, CallbackInfo ci) {
        if (!tag.contains("mugsmp_attente") || !((Object) this instanceof IManualCraftingState etat)) return;
        KeyCounter attente = new KeyCounter();
        ListTag liste = tag.getList("mugsmp_attente", Tag.TAG_COMPOUND);
        for (int i = 0; i < liste.size(); i++) {
            AEKey objet = AEKey.fromTagGeneric(registres, liste.getCompound(i));
            if (objet != null) attente.add(objet, liste.getCompound(i).getLong("#"));
        }
        etat.eap$setManualWaiting(attente);
    }
}
