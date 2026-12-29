package fr.mugsmp.correctif.mixin.ae2;

import com.extendedae_plus.content.matrix.*;
import com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/**
 * Un bloc de la super matrice rechargeait son chunk pendant que le serveur le déchargeait.
 */
@Mixin(value = {SuperAssemblerMatrixBlockEntity.class, UploadCoreBlockEntity.class, PatternCorePlusBlockEntity.class, CrafterCorePlusBlockEntity.class, SpeedCorePlusBlockEntity.class}, remap = false)
public abstract class MatriceEtatMixin {
    @Inject(method = "eap$updateSuperMatrixStatus", at = @At("HEAD"), cancellable = true)
    private void mugsmp$pasDeRecharge(CallbackInfo ci) {
        BlockEntity b = (BlockEntity) (Object) this;
        if (b.getLevel() != null && !b.getLevel().hasChunkAt(b.getBlockPos())) ci.cancel();
    }
}
