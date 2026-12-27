package fr.mugsmp.correctif.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import velrondevs.botania.common.item.equipment.tool.elementium.ElementiumAxeItem;
import velrondevs.botania.common.item.equipment.tool.SoulscribeItem;

/** La hache en élémentium et l'enderlame s'usaient deux fois par coup : une fois par Botania, une fois par le jeu. */
@Mixin(value = {ElementiumAxeItem.class, SoulscribeItem.class}, remap = false)
abstract class UsureBotaniaMixin {
    @Redirect(method = "hurtEnemy", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private void mugsmp$uneSeuleFois(ItemStack objet, int usure, LivingEntity porteur, EquipmentSlot place) {
    }
}
