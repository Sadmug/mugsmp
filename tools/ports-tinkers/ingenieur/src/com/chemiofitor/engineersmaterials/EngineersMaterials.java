package com.chemiofitor.engineersmaterials;

import com.chemiofitor.engineersmaterials.common.BacktankNetwork;
import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.chemiofitor.engineersmaterials.common.modifier.GogglesModifier;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(EngineersMaterials.MODID)
public class EngineersMaterials {
    public static final String MODID = "engineersmaterials";

    public EngineersMaterials(IEventBus bus) {
        CTModifiers.register();
        bus.addListener(BacktankNetwork::register);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            BacktankUtil.addBacktankSupplier(DivingEquipment::supply);
            GogglesItem.addIsWearingPredicate(GogglesModifier::isWearingGoggles);
        }));
    }

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
