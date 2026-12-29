package fr.mugsmp.correctif.mixin.ae2;

import com.extendedae_plus.network.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
/**
 * Le terminal de modèles ouvrait à distance n'importe quel bloc posé contre un fournisseur, y compris un
 * coffre à code de SecurityCraft sans demander le code.
 */
@Mixin(value = {OpenProviderUiC2SPacket.class, CraftingMonitorJumpC2SPacket.class}, remap = false)
public abstract class OuvertureMixin {
    @WrapOperation(method = "lambda$handle$2", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;openMenu(Lnet/minecraft/world/MenuProvider;Lnet/minecraft/core/BlockPos;)Ljava/util/OptionalInt;"))
    private static OptionalInt mugsmp$permis(ServerPlayer p, MenuProvider m, BlockPos b, Operation<OptionalInt> o) {
        // La distance et la serrure se lisent dans la dimension du joueur : ailleurs, elles ne valent rien.
        if (m instanceof BlockEntity e && e.getLevel() != p.level()) return OptionalInt.empty();
        return !p.canInteractWithBlock(b, 4.0) || BuiltInRegistries.BLOCK.getKey(p.serverLevel().getBlockState(b).getBlock()).getNamespace().equals("securitycraft") ? OptionalInt.empty() : o.call(p, m, b);
    }
}
