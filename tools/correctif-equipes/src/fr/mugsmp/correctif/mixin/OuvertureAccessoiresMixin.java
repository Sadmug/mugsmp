package fr.mugsmp.correctif.mixin;

import fr.mugsmp.correctif.MenuAccessoires;
import io.wispforest.accessories.Accessories;
import io.wispforest.accessories.menu.AccessoriesMenuVariant;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Le bouton et la touche des accessoires ouvrent l'inventaire complet avec son panneau. Les accessoires
 * d'une autre créature et l'écran « expérimental » d'Accessories s'ouvrent comme avant.
 */
@Mixin(value = Accessories.class, remap = false)
public abstract class OuvertureAccessoiresMixin {
    @Inject(
        method = "openAccessoriesMenu(Lnet/minecraft/world/entity/player/Player;Lio/wispforest/accessories/menu/AccessoriesMenuVariant;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V",
        at = @At("HEAD"), cancellable = true)
    private static void mugsmp$inventaireComplet(Player joueur, AccessoriesMenuVariant ecran, LivingEntity cible, ItemStack tenu, CallbackInfo ci) {
        if (ecran == AccessoriesMenuVariant.ORIGINAL && (cible == null || cible == joueur) && joueur instanceof ServerPlayer serveur) {
            MenuAccessoires.ouvrir(serveur, tenu);
            ci.cancel();
        }
    }
}
