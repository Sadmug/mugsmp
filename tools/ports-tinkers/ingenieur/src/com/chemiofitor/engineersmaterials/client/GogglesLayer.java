package com.chemiofitor.engineersmaterials.client;

import com.chemiofitor.engineersmaterials.EngineersMaterials;
import com.chemiofitor.engineersmaterials.common.modifier.GogglesModifier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;

@net.neoforged.fml.common.EventBusSubscriber(modid = EngineersMaterials.MODID, value = Dist.CLIENT, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class GogglesLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final ItemStack goggles = AllItems.GOGGLES.asStack();
    private static final boolean HAS_CURIOS = ModList.get().isLoaded("curios");

    private GogglesLayer(PlayerRenderer renderer) {
        super(renderer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer)
                renderer.addLayer(new GogglesLayer(renderer));
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float swing, float speed, float partial, float age, float yaw, float pitch) {
        if (player.isInvisible() || player.isSpectator() || !GogglesModifier.isWearingGoggles(player)
                || (HAS_CURIOS && CuriosCompat.visible(player))) return;
        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        // Match Create's helmet offset and HEAD transform, without a simulated Curios slot.
        pose.translate(0, -0.25, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.scale(0.625f, 0.625f, 0.625f);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.translate(0, -0.25, 0);
        Minecraft.getInstance().getItemRenderer().renderStatic(goggles, ItemDisplayContext.HEAD, light,
                OverlayTexture.NO_OVERLAY, pose, buffers, player.level(), player.getId());
        pose.popPose();
    }

    private static final class CuriosCompat {
        static boolean visible(AbstractClientPlayer player) {
            return CuriosApi.getCuriosInventory(player).map(inv -> {
                for (var slots : inv.getCurios().values()) {
                    var renders = slots.getRenders();
                    for (int i = 0; i < slots.getSlots(); i++) {
                        var stack = slots.getCosmeticStacks().getStackInSlot(i);
                        if (stack.isEmpty() && i < renders.size() && renders.get(i))
                            stack = slots.getStacks().getStackInSlot(i);
                        if (AllItems.GOGGLES.isIn(stack)) return true;
                    }
                }
                return false;
            }).orElse(false);
        }
    }
}
