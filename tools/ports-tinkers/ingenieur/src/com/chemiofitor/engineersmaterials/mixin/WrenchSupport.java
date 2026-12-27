package com.chemiofitor.engineersmaterials.mixin;

import com.chemiofitor.engineersmaterials.common.modifier.WrenchModifier;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.wrench.WrenchEventHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = WrenchEventHandler.class, remap = false)
public class WrenchSupport {
    @ModifyExpressionValue(method = "useOwnWrenchLogicForCreateBlocks",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
    private static boolean em$toolWrench(boolean wrench, @Local ItemStack stack) {
        return wrench || WrenchModifier.isWrench(stack);
    }
}
