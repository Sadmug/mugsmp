package com.chemiofitor.engineersmaterials.common.modifier;

import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import modernmods.modernfoundry.library.modifiers.impl.NoLevelsModifier;

public class DivingWeightsModifier extends NoLevelsModifier {
    public static boolean hasDivingWeights(LivingEntity entity) {
        return DivingEquipment.active(entity.getItemBySlot(EquipmentSlot.FEET), CTModifiers.DIVING_WEIGHTS.id);
    }
}
