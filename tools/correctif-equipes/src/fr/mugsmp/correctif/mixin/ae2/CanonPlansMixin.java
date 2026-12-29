package fr.mugsmp.correctif.mixin.ae2;

import com.simibubi.create.foundation.utility.BlockHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Le canon à plans ME appelle une fonction que Create 6.0.10 a changée : le serveur plantait au premier bloc posé. */
@Pseudo
@Mixin(targets = "com.loliball.appliedcreate.cannon.MEBlueprintCannonBlockEntity", remap = false)
public abstract class CanonPlansMixin {
    @Redirect(method = "launchBlockOrBelt", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/foundation/utility/BlockHelper;prepareBlockEntityData(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag mugsmp$donneesDuBloc(BlockState etat, BlockEntity bloc) {
        return BlockHelper.prepareBlockEntityData(((BlockEntity) (Object) this).getLevel(), etat, bloc);
    }
}
