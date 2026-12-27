package com.chemiofitor.engineersmaterials.common.modifier;

import com.chemiofitor.engineersmaterials.index.CTModifiers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import modernmods.modernfoundry.library.modifiers.impl.NoLevelsModifier;

public class GogglesModifier extends NoLevelsModifier {
    public static boolean isWearingGoggles(Player player) {
        return DivingEquipment.active(player.getItemBySlot(EquipmentSlot.HEAD), CTModifiers.GOGGLES.id);
    }
}
