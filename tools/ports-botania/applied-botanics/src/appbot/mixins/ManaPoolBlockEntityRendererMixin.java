package appbot.mixins;

import javax.annotation.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import appbot.block.FluixPoolBlockEntity;
import velrondevs.botania.client.render.block_entity.ManaPoolBlockEntityRenderer;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

/**
 * Les parois du bassin de Fluix font un pixel, pas deux : la surface du mana commence à 1/16, comme avec le
 * getInnerShape du Botania officiel (reprend le mixin d'Applied Botanics 1.5.2 pour ce même moteur de rendu).
 */
@Mixin(value = ManaPoolBlockEntityRenderer.class, remap = false)
public class ManaPoolBlockEntityRendererMixin {

    @ModifyVariable(method = "render(Lvelrondevs/botania/common/block/block_entity/mana/ManaPoolBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("STORE"), index = 10, require = 0)
    private int modifyInsideUVStart(int variable, @Nullable ManaPoolBlockEntity pool) {
        return pool instanceof FluixPoolBlockEntity ? 1 : variable;
    }
}
