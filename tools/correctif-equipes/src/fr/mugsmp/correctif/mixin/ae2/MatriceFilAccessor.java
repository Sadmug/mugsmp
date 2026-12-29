package fr.mugsmp.correctif.mixin.ae2;

import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixCluster$VirtualThreadTask", remap = false)
public interface MatriceFilAccessor {
    @Accessor("pattern") IMolecularAssemblerSupportedPattern mugsmp$modele();
    @Accessor("grid") ItemStack[] mugsmp$grille();
    @Accessor("amount") long mugsmp$fabrications();
}
