package com.chemiofitor.engineersmaterials.mixin;

import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BacktankUtil.class)
public class BacktankConsumption {
    @Inject(method = "consumeAir", at = @At("RETURN"), remap = false)
    private static void em$saveAir(LivingEntity wearer, ItemStack tank, int amount, CallbackInfo ci) {
        DivingEquipment.consumed(wearer, tank);
    }
}
