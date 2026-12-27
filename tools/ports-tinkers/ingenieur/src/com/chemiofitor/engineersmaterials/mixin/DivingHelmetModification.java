package com.chemiofitor.engineersmaterials.mixin;

import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DivingHelmetItem.class)
public class DivingHelmetModification {
    @Inject(method = "getWornItem", at = @At("RETURN"), cancellable = true, remap = false)
    private static void em$worn(Entity entity, CallbackInfoReturnable<ItemStack> result) {
        if (!result.getReturnValue().isEmpty() || !(entity instanceof LivingEntity living)) return;
        ItemStack armor = living.getItemBySlot(EquipmentSlot.HEAD);
        if (DivingEquipment.active(armor, CTModifiers.DIVING_MASK.id)) {
            // Create checks the concrete item for lava movement and fire resistance.
            result.setReturnValue(DivingEquipment.netherite(armor)
                    ? AllItems.NETHERITE_DIVING_HELMET.asStack() : AllItems.COPPER_DIVING_HELMET.asStack());
        }
    }
}
