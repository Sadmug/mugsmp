package fr.mugsmp.correctif.mixin.fluidite;

import com.aetherteam.aether.item.accessories.cape.CapeItem;
import com.aetherteam.aether.mixin.AetherMixinHooks;
import io.wispforest.accessories.Accessories;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * L'Aether lance deux flux parallèles pour lire la première case de cape, environ
 * 77 fois par joueur visible et par image. On lit la case directement : même résultat.
 */
@Mixin(value = AetherMixinHooks.class, remap = false)
public abstract class AetherCapeMixin {
    @Inject(method = "isCapeVisible", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$lireLaCase(LivingEntity porteur, CallbackInfoReturnable<ItemStack> cir) {
        AccessoriesCapability accessoires = AccessoriesCapability.get(porteur);
        AccessoriesContainer capes = accessoires == null ? null : accessoires.getContainer(CapeItem.getStaticIdentifier());
        if (capes == null || capes.getAccessories().getContainerSize() == 0) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemStack cape = capes.getAccessories().getItem(0);
        if (capes.getCosmeticAccessories().getContainerSize() > 0) {
            ItemStack deco = capes.getCosmeticAccessories().getItem(0);
            if (!deco.isEmpty() && Accessories.config().clientOptions.showCosmeticAccessories()) {
                cape = deco;
            }
        }
        cir.setReturnValue(capes.shouldRender(0) ? cape : ItemStack.EMPTY);
    }
}
