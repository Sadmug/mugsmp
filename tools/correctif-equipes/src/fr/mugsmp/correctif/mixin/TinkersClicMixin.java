package fr.mugsmp.correctif.mixin;

import modernmods.modernfoundry.tools.logic.InteractionHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Avec un plastron de Tinkers, le clic à main vide sautait une étape : les machines de Create ne répondaient plus. */
@Mixin(InteractionHandler.class)
abstract class TinkersClicMixin {
    @Redirect(method = "chestplateInteractWithBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;useWithoutItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private static InteractionResult mugsmp$clic(BlockState bloc, Level monde, Player joueur, BlockHitResult vise,
                                                PlayerInteractEvent.RightClickBlock event) {
        InteractionHand main = event.getHand();
        ItemInteractionResult resultat = bloc.useItemOn(joueur.getItemInHand(main), monde, joueur, main, vise);
        if (resultat.consumesAction()) return resultat.result();
        if (resultat == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION && main == InteractionHand.MAIN_HAND) {
            return bloc.useWithoutItem(monde, joueur, vise);
        }
        return InteractionResult.PASS;
    }
}
