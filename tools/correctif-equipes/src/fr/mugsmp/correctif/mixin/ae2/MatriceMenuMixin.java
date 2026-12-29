package fr.mugsmp.correctif.mixin.ae2;

import appeng.helpers.InventoryAction;
import com.extendedae_plus.content.matrix.supermatrix.*;
import com.extendedae_plus.menu.SuperAssemblerMatrixMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
/**
 * Un joueur cassait un cœur de la super matrice pendant qu'un autre en gardait l'écran ouvert : les
 * modèles tombaient au sol et restaient dans l'écran. Il se ferme maintenant avec la structure.
 */
@Mixin(value = SuperAssemblerMatrixMenu.class, remap = false)
public abstract class MatriceMenuMixin {
    @Shadow @Final private SuperAssemblerMatrixBlockEntity host;
    @Unique private SuperAssemblerMatrixCluster mugsmp$ouverte;
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mugsmp$retient(int id, Inventory i, SuperAssemblerMatrixBlockEntity h, CallbackInfo ci) {
        mugsmp$ouverte = h.eap$getSuperMatrixCluster();
    }
    @Unique private boolean mugsmp$morte() {
        return mugsmp$ouverte == null || mugsmp$ouverte.isDestroyed() || host.eap$getSuperMatrixCluster() != mugsmp$ouverte;
    }
    @Inject(method = "doAction", at = @At("HEAD"), cancellable = true)
    private void mugsmp$garde(ServerPlayer p, InventoryAction a, int s, long id, CallbackInfo ci) {
        if (mugsmp$morte()) { ci.cancel(); p.closeContainer(); }
    }
    @Inject(method = "transferStackToMenu", at = @At("HEAD"), cancellable = true)
    private void mugsmp$garde2(ItemStack s, CallbackInfoReturnable<Integer> cir) {
        if (mugsmp$morte()) cir.setReturnValue(0);
    }
}
