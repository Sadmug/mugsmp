package fr.mugsmp.correctif.mixin.fluidite;

import com.bay4lly.secretrooms.server.blocks.SecretBaseBlock;
import fr.mugsmp.correctif.client.PanneauSecret;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Un bloc de Secret Rooms se présente à ses voisins comme le bloc qu'il copie :
 * les textures connectées du mur (Fusion, Athena) continuent jusqu'à lui.
 */
@Mixin(SecretBaseBlock.class)
abstract class SecretApparenceMixin {
    public BlockState getAppearance(BlockState etat, BlockAndTintGetter monde, BlockPos pos, Direction cote,
                                    BlockState demandeur, BlockPos posDemandeur) {
        if (PanneauSecret.ouvert(etat)) return etat;
        return SecretBaseBlock.getMirrorState(monde, pos).orElse(etat);
    }
}
