package fr.mugsmp.correctif.mixin.ae2;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Le constructeur de matrice posait une partie des blocs au-dessus de la limite du monde, échouait, puis
 * remboursait tout : les blocs posés étaient gratuits. La structure fait 16 blocs de haut.
 */
@Pseudo
@Mixin(targets = "com.extendedae_plus.content.matrix.supermatrix.UltimateSuperAssemblerMatrixStructure", remap = false)
public abstract class MatriceConstructeurMixin {
    @Inject(method = "findFirstObstruction(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Ljava/util/List;)Lnet/minecraft/core/BlockPos;", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$hauteur(ServerLevel monde, BlockPos origine, List<?> plan, CallbackInfoReturnable<BlockPos> cir) {
        if (origine.getY() < monde.getMinBuildHeight() || origine.getY() + 15 >= monde.getMaxBuildHeight()) cir.setReturnValue(origine);
    }
}
