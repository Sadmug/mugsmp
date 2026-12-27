package com.chemiofitor.engineersmaterials.client;

import com.chemiofitor.engineersmaterials.EngineersMaterials;
import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import modernmods.modernfoundry.tools.client.ToolContainerScreen;

@net.neoforged.fml.common.EventBusSubscriber(modid = EngineersMaterials.MODID, value = Dist.CLIENT)
public final class BacktankGauge {
    private static final ResourceLocation TOOLBOX = ResourceLocation.fromNamespaceAndPath("create", "textures/gui/toolbox.png");

    private static Slot findMount(ToolContainerScreen screen) {
        var menu = screen.getMenu();
        int index = DivingEquipment.mountSlot(menu.getTool());
        if (index < 0 || index >= menu.getItemHandler().getSlots()) return null;
        return menu.getSlot(menu.getToolInventoryStart() + index);
    }

    @SubscribeEvent
    public static void render(ContainerScreenEvent.Render.Background event) {
        if (!(event.getContainerScreen() instanceof ToolContainerScreen screen)) return;
        Slot slot = findMount(screen);
        if (slot == null) return;
        var g = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int left = screen.getGuiLeft(), top = screen.getGuiTop();
        var tank = slot.getItem();
        int capacity = tank.isEmpty() ? 0 : BacktankUtil.maxAir(tank);
        float air = tank.isEmpty() ? 0 : BacktankUtil.getAir(tank);
        int percent = capacity <= 0 ? 0 : Mth.clamp((int)(100 * air / capacity), 0, 100);
        int x = left - 1, y = top - 37;
        if (y < 0) {
            if (left < 101) return;
            x = left - 99;
            y = top + slot.y - 8;
        }
        int w = x < left - 1 ? 96 : 178;
        g.blit(TOOLBOX, x, y, 0, 0, w - 12, 15);
        g.blit(TOOLBOX, x + w - 12, y, 167, 0, 12, 15);
        var title = Component.translatable("modifier.engineersmaterials.backtank_mount");
        g.drawString(font, font.plainSubstrByWidth(title.getString(), w - 10), x + 5, y + 3, 0x392819, false);
        g.fill(x, y + 15, x + w, y + 35, 0xff30241e);
        g.fill(x + 2, y + 16, x + w - 2, y + 34, 0xff534037);
        String label = tank.isEmpty() ? Component.translatable("gui.engineersmaterials.insert_tank").getString()
                : percent + "%   " + (int)air + "/" + capacity + " s";
        g.drawString(font, font.plainSubstrByWidth(label, w - 10), x + 5, y + 17, 0xffebb6, false);
        g.fill(x + 5, y + 28, x + w - 5, y + 32, 0xff211916);
        int end = x + 5 + (w - 10) * percent / 100;
        g.fill(x + 5, y + 28, end, y + 32, percent <= 10 ? 0xffec8156 : 0xff59cfcb);
        for (int i = 1; i < 10; i++) {
            int tick = x + 5 + (w - 10) * i / 10;
            g.fill(tick, y + 28, tick + 1, y + 30, 0xff30241e);
        }
    }
}
