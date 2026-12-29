package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixCluster;
import fr.mugsmp.correctif.MatriceDepot;
import fr.mugsmp.correctif.MatriceDette;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Enregistre dans le monde ce que la super matrice doit encore rendre. Voir MatriceMixin. */
@Pseudo
@Mixin(targets = "com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixBlockEntity", remap = false)
public abstract class MatriceBlocMixin implements MatriceDepot {
    @Shadow private boolean core;
    @Shadow private SuperAssemblerMatrixCluster superCluster;
    @Unique private final KeyCounter mugsmp$depot = new KeyCounter();

    @Override
    public KeyCounter mugsmp$depot() {
        return mugsmp$depot;
    }

    @Inject(method = "saveAdditional(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At("TAIL"))
    private void mugsmp$ecrire(CompoundTag tag, HolderLookup.Provider registres, CallbackInfo ci) {
        KeyCounter total = new KeyCounter();
        total.addAll(mugsmp$depot);
        if (core && (Object) superCluster instanceof MatriceDette dette) total.addAll(dette.mugsmp$dette());
        ListTag liste = new ListTag();
        for (var e : total) {
            if (e.getLongValue() > 0) liste.add(GenericStack.writeTag(registres, new GenericStack(e.getKey(), e.getLongValue())));
        }
        if (!liste.isEmpty()) tag.put("mugsmp_du", liste);
    }

    @Inject(method = "loadTag(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At("TAIL"))
    private void mugsmp$lire(CompoundTag tag, HolderLookup.Provider registres, CallbackInfo ci) {
        mugsmp$depot.clear();
        ListTag liste = tag.getList("mugsmp_du", Tag.TAG_COMPOUND);
        for (int i = 0; i < liste.size(); i++) {
            GenericStack g = GenericStack.readTag(registres, liste.getCompound(i));
            if (g != null) mugsmp$depot.add(g.what(), g.amount());
        }
    }

    /** Bloc cassé avec une dette : un bloc voisin la reprend, sinon elle tombe au sol. */
    @Inject(method = "setRemoved()V", at = @At("TAIL"))
    private void mugsmp$transmettre(CallbackInfo ci) {
        BlockEntity moi = (BlockEntity) (Object) this;
        BlockPos ici = moi.getBlockPos();
        if (mugsmp$depot.isEmpty() || !(moi.getLevel() instanceof ServerLevel monde) || !monde.isLoaded(ici)
                || monde.getBlockState(ici).is(moi.getBlockState().getBlock())) return;
        for (BlockPos p : BlockPos.betweenClosed(ici.offset(-1, -1, -1), ici.offset(1, 1, 1))) {
            if (p.equals(ici) || !monde.isLoaded(p)) continue;
            BlockEntity voisin = monde.getBlockEntity(p);
            if (voisin instanceof MatriceDepot d && !voisin.isRemoved()) {
                d.mugsmp$depot().addAll(mugsmp$depot);
                mugsmp$depot.clear();
                voisin.setChanged();
                return;
            }
        }
        List<ItemStack> objets = new ArrayList<>();
        for (var e : mugsmp$depot) e.getKey().addDrops(e.getLongValue(), objets, monde, ici);
        mugsmp$depot.clear();
        for (ItemStack o : objets) Block.popResource(monde, ici, o);
    }
}
