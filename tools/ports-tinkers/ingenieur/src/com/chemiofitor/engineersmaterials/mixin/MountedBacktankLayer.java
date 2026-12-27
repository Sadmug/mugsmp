package com.chemiofitor.engineersmaterials.mixin;

import com.chemiofitor.engineersmaterials.common.DivingEquipment;
import com.simibubi.create.content.equipment.armor.BacktankArmorLayer;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BacktankArmorLayer.class)
public class MountedBacktankLayer {
    // Only change the layer's model lookup. Keep Create's transforms and animated cogs.
    @Redirect(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/equipment/armor/BacktankItem;getWornBy(Lnet/minecraft/world/entity/Entity;)Lcom/simibubi/create/content/equipment/armor/BacktankItem;"),
            remap = false)
    private BacktankItem em$mountedTank(Entity entity) {
        BacktankItem worn = BacktankItem.getWornBy(entity);
        if (worn != null || !(entity instanceof LivingEntity living) || living.isInvisible()) return worn;
        var stack = DivingEquipment.mountedTank(living.getItemBySlot(EquipmentSlot.CHEST));
        return stack.getItem() instanceof BacktankItem tank ? tank : null;
    }
}
