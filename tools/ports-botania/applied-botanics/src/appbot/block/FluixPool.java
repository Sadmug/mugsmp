package appbot.block;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.common.block.mana.ManaPoolBlock;

public class FluixPool extends ManaPoolBlock {

    public FluixPool() {
        // DEFAULT : même contenance (1 000 000) et modèle posé dans le tronçon. FABULOUS ferait dessiner le modèle par le
        // moteur de rendu à chaque image pour une teinte arc-en-ciel que ce modèle n'utilise pas.
        super(Variant.DEFAULT, BlockBehaviour.Properties.ofFullCopy(BotaniaBlocks.livingrock));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluixPoolBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        var ticker = super.getTicker(level, state, type);
        if (ticker == null || level.isClientSide) {
            return ticker;
        }
        return (l, pos, s, blockEntity) -> {
            if (blockEntity instanceof FluixPoolBlockEntity pool) {
                pool.reglerEcart();
            }
            ticker.tick(l, pos, s, blockEntity);
        };
    }

    @Override
    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity,
            ItemStack itemStack) {
        if (livingEntity instanceof Player player
                && level.getBlockEntity(blockPos) instanceof FluixPoolBlockEntity blockEntity) {
            blockEntity.getMainNode().setOwningPlayer(player);
        }
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof FluixPoolBlockEntity pool ? pool.calculateComparatorLevel() : 0;
    }
}
