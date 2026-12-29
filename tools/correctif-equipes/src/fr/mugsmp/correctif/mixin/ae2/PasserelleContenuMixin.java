package fr.mugsmp.correctif.mixin.ae2;

import com.tom.stockbridge.ae.AbstractAEStockBridgeBlockEntity;
import com.tom.stockbridge.util.StockBridgeInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** Casser la passerelle faisait disparaître les objets en transit. */
@Pseudo
@Mixin(targets = "com.tom.stockbridge.ae.AEStockBridgeBlockEntity", remap = false)
public abstract class PasserelleContenuMixin extends AbstractAEStockBridgeBlockEntity {
    @Shadow private StockBridgeInventory inv;

    private PasserelleContenuMixin(BlockEntityType<?> type, BlockPos pos, BlockState etat) {
        super(type, pos, etat);
    }

    @Override
    public void destroy() {
        super.destroy();
        mugsmp$vider(inv.insertW);
        mugsmp$vider(inv.extractW);
    }

    @Unique
    private void mugsmp$vider(IItemHandler cases) {
        for (int i = 0; i < cases.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), cases.extractItem(i, 64, false));
        }
    }
}
