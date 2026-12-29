package fr.mugsmp.correctif.mixin.ae2;

import com.extendedae_plus.network.CraftingMonitorJumpC2SPacket;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
/**
 * Le moniteur de fabrication ouvrait le bloc aux mêmes coordonnées dans la dimension du joueur.
 */
@Mixin(value = CraftingMonitorJumpC2SPacket.class, remap = false)
public abstract class SautMoniteurMixin {
    @WrapOperation(method = "lambda$handle$2", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;serverLevel()Lnet/minecraft/server/level/ServerLevel;"))
    private static ServerLevel mugsmp$monde(ServerPlayer p, Operation<ServerLevel> o, @Local(name = "pbe") BlockEntity b) { return b.getLevel() instanceof ServerLevel l ? l : o.call(p); }
}
