package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.stacks.AEKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixCluster$BatchTask", remap = false)
public interface MatriceTacheAccessor {
    @Accessor("outputKey") AEKey mugsmp$objet();
    @Accessor("outputAmount") long mugsmp$parFabrication();
    @Accessor("pending") long mugsmp$fabrications();
}
