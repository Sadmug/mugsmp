package mrthomas20121.thermalweaponry.client;

import mrthomas20121.thermalweaponry.TinkersWeaponry;
import mrthomas20121.thermalweaponry.init.TinkersWeaponryItems;
import net.minecraft.client.color.item.ItemColors;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import modernmods.modernfoundry.library.client.model.TinkerItemProperties;

import static modernmods.modernfoundry.library.client.model.tools.ToolModel.registerItemColors;

@net.neoforged.fml.common.EventBusSubscriber(value = Dist.CLIENT, modid = TinkersWeaponry.MOD_ID, bus = net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public class ClientEvents {

    @SubscribeEvent
    static void clientSetupEvent(FMLClientSetupEvent event) {

        event.enqueueWork(() -> {
            TinkerItemProperties.registerToolProperties(TinkersWeaponryItems.GREATSWORD);
            TinkerItemProperties.registerToolProperties(TinkersWeaponryItems.LANCE);
            TinkerItemProperties.registerToolProperties(TinkersWeaponryItems.PIKE);
            TinkerItemProperties.registerToolProperties(TinkersWeaponryItems.MORNINGSTAR);
        });
    }

    @SubscribeEvent
    static void itemColors(RegisterColorHandlersEvent.Item event) {
        final ItemColors colors = event.getItemColors();

        registerItemColors(colors, TinkersWeaponryItems.GREATSWORD);
        registerItemColors(colors, TinkersWeaponryItems.LANCE);
        registerItemColors(colors, TinkersWeaponryItems.PIKE);
        registerItemColors(colors, TinkersWeaponryItems.MORNINGSTAR);

    }
}
