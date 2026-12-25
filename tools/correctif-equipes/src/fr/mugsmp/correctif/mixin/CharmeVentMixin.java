package fr.mugsmp.correctif.mixin;

import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Le charme du vent lit la touche Espace, même côté serveur : un serveur dédié
 * plantait dès qu'un joueur l'équipait. Il n'y fait plus rien.
 */
@Mixin(targets = "yaboichips.charmsrewrite.common.charms.WindCharm", remap = false)
public abstract class CharmeVentMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void mugsmp$sansClavier(ItemStack pile, SlotReference place, CallbackInfo retour) {
        if (FMLEnvironment.dist.isDedicatedServer()) {
            retour.cancel();
        }
    }
}
