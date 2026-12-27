package fr.mugsmp.correctif;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import velrondevs.botania.common.block.block_entity.red_string.RedStringBlockEntity;
import velrondevs.botania.common.block.block_entity.red_string.RedStringContainerBlockEntity;

/**
 * Inventaire d'un conteneur à ficelle rouge de Botania. Le coffre relié est recherché à chaque appel : une trémie
 * ou un tuyau qui garde cet inventaire en mémoire ne peut plus puiser dans un coffre cassé, agrandi ou remplacé.
 */
public record ConteneurRelie(RedStringContainerBlockEntity conteneur, Direction cote) implements IItemHandler {
    private IItemHandler cible() {
        Level monde = conteneur.getLevel();
        BlockPos lien = conteneur.getBinding();
        if (monde == null || lien == null || conteneur.isRemoved() || !monde.isLoaded(lien)) return EmptyItemHandler.INSTANCE;
        BlockEntity coffre = monde.getBlockEntity(lien);
        if (coffre == null || coffre instanceof RedStringBlockEntity) return EmptyItemHandler.INSTANCE;
        IItemHandler inventaire = monde.getCapability(Capabilities.ItemHandler.BLOCK, lien, coffre.getBlockState(), coffre, cote);
        return inventaire == null ? EmptyItemHandler.INSTANCE : inventaire;
    }

    @Override
    public int getSlots() {
        return cible().getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int place) {
        IItemHandler cible = cible();
        return place < cible.getSlots() ? cible.getStackInSlot(place) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int place, ItemStack pile, boolean essai) {
        IItemHandler cible = cible();
        return place < cible.getSlots() ? cible.insertItem(place, pile, essai) : pile;
    }

    @Override
    public ItemStack extractItem(int place, int nombre, boolean essai) {
        IItemHandler cible = cible();
        return place < cible.getSlots() ? cible.extractItem(place, nombre, essai) : ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int place) {
        IItemHandler cible = cible();
        return place < cible.getSlots() ? cible.getSlotLimit(place) : 0;
    }

    @Override
    public boolean isItemValid(int place, ItemStack pile) {
        IItemHandler cible = cible();
        return place < cible.getSlots() && cible.isItemValid(place, pile);
    }
}
