package fr.mugsmp.correctif.mixin;

import modernmods.hilt.block.InventoryBlock;
import modernmods.modernfoundry.smeltery.block.controller.HeaterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Tinkers cherchait le contenu d'une table une fois le bloc déjà remplacé par de l'air : tout était perdu.
 * Le chauffage lâche déjà une copie de son contenu, il est laissé tel quel pour ne rien dupliquer.
 */
@Mixin(InventoryBlock.class)
abstract class TinkersContenuMixin {
    @Redirect(method = "onRemove", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getCapability(Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/minecraft/core/BlockPos;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object mugsmp$contenu(Level monde, BlockCapability<Object, Object> genre, BlockPos pos, Object cote,
                                  BlockState ancien, Level memeMonde, BlockPos memePos, BlockState nouveau, boolean deplace) {
        if ((Object) this instanceof HeaterBlock) return null;
        return monde.getCapability(genre, pos, ancien, monde.getBlockEntity(pos), cote);
    }
}
