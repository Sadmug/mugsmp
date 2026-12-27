package com.chemiofitor.engineersmaterials.client;

import com.chemiofitor.engineersmaterials.EngineersMaterials;
import com.chemiofitor.engineersmaterials.common.BacktankNetwork;
import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@net.neoforged.fml.common.EventBusSubscriber(modid = EngineersMaterials.MODID, value = Dist.CLIENT, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class BacktankKey {
    private static final KeyMapping OPEN = new KeyMapping("key.engineersmaterials.open_backtank",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.modernfoundry");

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
        NeoForge.EVENT_BUS.addListener(BacktankKey::tick);
    }

    private static void tick(ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        while (OPEN.consumeClick()) {
            if (client.screen == null && client.player != null &&
                    DivingEquipment.active(client.player.getItemBySlot(EquipmentSlot.CHEST), CTModifiers.BACKTANK_MOUNT.id)) {
                BacktankNetwork.requestOpen();
            }
        }
    }
}
