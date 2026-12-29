package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.stacks.AEKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixCluster$BatchPlan", remap = false)
public interface MatriceLotAccessor {
    @Accessor("outputKey") AEKey mugsmp$objet();
    @Accessor("outputAmount") long mugsmp$parFabrication();
    @Accessor("batchSize") long mugsmp$fabrications();
}
