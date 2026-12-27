package com.chemiofitor.engineersmaterials.mixin;

import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.chemiofitor.engineersmaterials.index.CTModifiers;
import com.simibubi.create.content.equipment.armor.NetheriteDivingHandler;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import modernmods.modernfoundry.library.tools.item.IModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetheriteDivingHandler.class)
public class NetheriteSuit {
    @Inject(method = "onLivingEquipmentChange", at = @At("HEAD"), cancellable = true, remap = false)
    private static void em$checkSlot(LivingEquipmentChangeEvent event, CallbackInfo ci) {
        var stack = event.getTo();
        if (!(stack.getItem() instanceof IModifiable)) return;
        boolean ready;
        switch (event.getSlot()) {
            case HEAD -> ready = DivingEquipment.netherite(stack)
                    && DivingEquipment.active(stack, CTModifiers.DIVING_MASK.id);
            case CHEST -> ready = DivingEquipment.heatReady(stack);
            case LEGS, FEET -> ready = DivingEquipment.netherite(stack);
            default -> { return; }
        }
        if (ready) NetheriteDivingHandler.setBit(event.getEntity(), event.getSlot());
        else NetheriteDivingHandler.clearBit(event.getEntity(), event.getSlot());
        ci.cancel();
    }
}
