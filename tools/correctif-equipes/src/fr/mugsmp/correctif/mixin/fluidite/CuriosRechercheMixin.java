package fr.mugsmp.correctif.mixin.fluidite;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;

/**
 * La couche Curios-Accessories recrée et retrie toutes les cases à chaque recherche. Si
 * aucun accessoire porté ne convient, on répond tout de suite « rien » ; sinon Curios répond.
 */
@Mixin(value = CurioInventoryCapability.class, remap = false)
public abstract class CuriosRechercheMixin {
    @Shadow
    @Final
    LivingEntity livingEntity;

    @Inject(
        method = "findFirstCurio(Ljava/util/function/Predicate;ZLjava/lang/String;)Ljava/util/Optional;",
        at = @At("HEAD"), cancellable = true)
    private void mugsmp$rienDePorte(Predicate<ItemStack> filtre, boolean inactifs, String cle, CallbackInfoReturnable<Optional<?>> cir) {
        AccessoriesCapability porte = AccessoriesCapability.get(this.livingEntity);
        if (porte == null) {
            return;
        }
        for (AccessoriesContainer cases : porte.getContainers().values()) {
            Container objets = cases.getAccessories();
            for (int i = 0; i < objets.getContainerSize(); i++) {
                ItemStack objet = objets.getItem(i);
                if (!objet.isEmpty() && filtre.test(objet)) {
                    return;
                }
            }
        }
        cir.setReturnValue(Optional.empty());
    }
}
