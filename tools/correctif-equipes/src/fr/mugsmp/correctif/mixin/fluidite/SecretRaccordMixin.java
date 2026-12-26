package fr.mugsmp.correctif.mixin.fluidite;

import com.bay4lly.secretrooms.client.SecretModelData;
import com.bay4lly.secretrooms.client.model.SecretBlockModel;
import com.bay4lly.secretrooms.server.blocks.SecretBaseBlock;
import fr.mugsmp.correctif.client.PanneauSecret;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Le bloc copié regarde ses voisins comme s'il était vraiment posé là, et son motif se raccorde. */
@Mixin(SecretBlockModel.class)
abstract class SecretRaccordMixin {
    @Shadow @Final private BakedModel model;

    @Shadow
    private boolean trueVision() {
        throw new AssertionError();
    }

    /** Une porte secrète ouverte restait dessinée comme un bloc plein : on montre son battant. */
    @Inject(method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;",
        at = @At("HEAD"), cancellable = true)
    private void mugsmp$battant(BlockState etat, Direction cote, RandomSource hasard, ModelData donnees, RenderType rendu,
                                CallbackInfoReturnable<List<BakedQuad>> cir) {
        if (etat == null || !PanneauSecret.ouvert(etat) || trueVision()) return;
        BlockState copie = donnees.get(SecretModelData.SRM_BLOCKSTATE);
        if (copie == null || copie.getBlock() instanceof SecretBaseBlock) return;
        cir.setReturnValue(PanneauSecret.dessiner(model, etat, Minecraft.getInstance().getBlockRenderer().getBlockModel(copie),
            copie, cote, hasard, donnees, rendu));
    }

    @Inject(method = "getModelData", at = @At("RETURN"), cancellable = true)
    private void mugsmp$raccorder(BlockAndTintGetter monde, BlockPos pos, BlockState etat, ModelData donnees,
                                  CallbackInfoReturnable<ModelData> cir) {
        ModelData secret = cir.getReturnValue();
        BlockState copie = secret.get(SecretModelData.SRM_BLOCKSTATE);
        if (copie == null || copie.getBlock() instanceof SecretBaseBlock || PanneauSecret.ouvert(etat)) return;
        ModelData voisins = Minecraft.getInstance().getBlockRenderer().getBlockModel(copie)
            .getModelData(monde, pos, copie, ModelData.EMPTY);
        if (voisins.getProperties().isEmpty()) return;
        ModelData.Builder tout = voisins.derive();
        for (ModelProperty<?> p : secret.getProperties()) mugsmp$garder(tout, secret, p);
        cir.setReturnValue(tout.build());
    }

    private static <T> void mugsmp$garder(ModelData.Builder tout, ModelData source, ModelProperty<T> p) {
        tout.with(p, source.get(p));
    }
}
