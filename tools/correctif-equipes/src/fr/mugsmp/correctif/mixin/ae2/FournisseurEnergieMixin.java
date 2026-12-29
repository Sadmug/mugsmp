package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.blockentity.networking.EnergyAcceptorBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fournisseur d'énergie de Create Applied Kinetics. Posé contre un coffre ou une machine, il faisait
 * planter le serveur. Il donnait aussi trente-quatre fois plus de courant qu'un moteur n'en demande
 * pour le faire tourner : il en rend maintenant autant que l'accepteur cinétique d'Applied Create.
 */
@Pseudo
@Mixin(targets = "com.forsteri.createappliedkinetics.content.energyProvider.EnergyProviderBlockEntity", remap = false)
public abstract class FournisseurEnergieMixin extends KineticBlockEntity {
    @Unique private static final double mugsmp$AE_PAR_TOUR = 15.0 / 256;

    private FournisseurEnergieMixin(BlockEntityType<?> type, BlockPos pos, BlockState etat) {
        super(type, pos, etat);
    }

    @Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
    private void mugsmp$courantJuste(CallbackInfo ci) {
        ci.cancel();
        super.tick();
        if (level == null || level.isClientSide) return;
        BlockPos voisin = worldPosition.relative(getBlockState().getValue(BlockStateProperties.FACING).getOpposite());
        if (!(level.getBlockEntity(voisin) instanceof EnergyAcceptorBlockEntity accepteur)) return;
        double courant = Math.abs(getSpeed()) * mugsmp$AE_PAR_TOUR;
        IGrid reseau = accepteur.getMainNode().getGrid();
        if (reseau != null) reseau.getEnergyService().injectPower(courant, Actionable.MODULATE);
        else accepteur.injectAEPower(courant, Actionable.MODULATE);
    }
}
