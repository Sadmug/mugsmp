package com.chemiofitor.engineersmaterials.common.modifier;

import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import modernmods.modernfoundry.library.modifiers.impl.NoLevelsModifier;
import net.minecraft.world.item.ItemStack;

public class WrenchModifier extends NoLevelsModifier {
    public static boolean isWrench(ItemStack stack) {
        return DivingEquipment.active(stack, CTModifiers.WRENCH.id);
    }
}
