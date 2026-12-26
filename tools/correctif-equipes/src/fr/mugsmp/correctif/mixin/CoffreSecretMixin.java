package fr.mugsmp.correctif.mixin;

import com.bay4lly.secretrooms.server.tileentity.SecretChestTileEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Le coffre secret restait ouvert même cassé ou à l'autre bout du monde (téléportation) : de quoi dupliquer
 * son contenu. Il se ferme maintenant comme un coffre normal.
 */
@Mixin(SecretChestTileEntity.class)
abstract class CoffreSecretMixin {
    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void mugsmp$aPortee(Player joueur, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Container.stillValidBlockEntity((BlockEntity) (Object) this, joueur));
    }
}
