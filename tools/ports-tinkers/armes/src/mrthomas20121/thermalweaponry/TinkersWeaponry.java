package mrthomas20121.thermalweaponry;

import mrthomas20121.thermalweaponry.init.TinkersWeaponryEffects;
import mrthomas20121.thermalweaponry.init.TinkersWeaponryItems;
import mrthomas20121.thermalweaponry.util.BashingModule;
import mrthomas20121.thermalweaponry.util.TinkersWeaponryEntityPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import modernmods.hilt.data.predicate.entity.LivingEntityPredicate;
import modernmods.modernfoundry.library.modifiers.modules.ModifierModule;

@Mod(TinkersWeaponry.MOD_ID)
public class TinkersWeaponry {

	public static final String MOD_ID = "tinkersweaponry";

	public TinkersWeaponry(IEventBus bus) {

		TinkersWeaponryItems.ITEMS.register(bus);
		TinkersWeaponryItems.CREATIVE_TABS.register(bus);
		TinkersWeaponryEffects.MOB_EFFECTS.register(bus);

		bus.addListener(this::registerSerializers);
	}

	public void registerSerializers(RegisterEvent event) {
		if (event.getRegistryKey() == Registries.RECIPE_SERIALIZER) {

			ModifierModule.LOADER.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "bashing"), BashingModule.LOADER);

			LivingEntityPredicate.LOADER.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "has_armor"), TinkersWeaponryEntityPredicate.HAS_ARMOR.getLoader());
		}
	}
}
