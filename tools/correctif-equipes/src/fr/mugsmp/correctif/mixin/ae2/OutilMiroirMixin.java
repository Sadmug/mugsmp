package fr.mugsmp.correctif.mixin.ae2;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * L'outil miroir parcourait bloc par bloc toute la zone entre deux clics, même à des milliers de blocs,
 * et chargeait tous les chunks : le serveur gelait. Un départ à plus de 32 blocs est oublié.
 */
@Pseudo
@Mixin(targets = "com.extendedae_plus.items.tools.MirrorPatternBindingToolItem", remap = false)
public abstract class OutilMiroirMixin {
    @Shadow
    private static GlobalPos getSelectedRangeStart(ItemStack outil) {
        throw new AssertionError();
    }

    @Shadow
    private static void clearSelectedRangeStart(ItemStack outil) {
        throw new AssertionError();
    }

    @Inject(method = "handleRangeBinding(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"))
    private void mugsmp$zoneTropGrande(Level monde, BlockPos clic, ItemStack outil, Player joueur, CallbackInfo ci) {
        GlobalPos depart = getSelectedRangeStart(outil);
        if (depart == null) return;
        BlockPos ecart = depart.pos().subtract(clic);
        if (Math.max(Math.abs(ecart.getX()), Math.max(Math.abs(ecart.getY()), Math.abs(ecart.getZ()))) > 32) clearSelectedRangeStart(outil);
    }
}
