package appbot.block;

import java.util.EnumSet;

import com.google.common.primitives.Ints;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import appbot.ABBlocks;
import appbot.ae2.ManaKey;
import appbot.ae2.SafeMana;
import appbot.mixins.ManaPoolBlockEntityAccessor;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import velrondevs.botania.common.block.mana.ManaPoolBlock;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.*;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.StorageHelper;
import appeng.api.util.AECableType;
import appeng.hooks.ticking.TickHandler;
import appeng.me.InWorldGridNode;
import appeng.me.helpers.BlockEntityNodeListener;
import appeng.me.helpers.IGridConnectedBlockEntity;

public class FluixPoolBlockEntity extends ManaPoolBlockEntity
        implements IInWorldGridNodeHost, IGridConnectedBlockEntity, SafeMana {

    private final ManaPoolBlockEntityAccessor mana = (ManaPoolBlockEntityAccessor) this;
    private final IManagedGridNode mainNode = GridHelper.createManagedNode(this, BlockEntityNodeListener.INSTANCE)
            .setFlags(GridFlags.REQUIRE_CHANNEL)
            .setVisualRepresentation(ABBlocks.FLUIX_MANA_POOL.get())
            .setInWorldNode(true)
            .setExposedOnSides(EnumSet.complementOf(EnumSet.of(Direction.UP)))
            .setTagName("proxy");
    private final IActionSource actionSource = IActionSource.ofMachine(mainNode::getNode);

    // work-around for saveAdditional querying the grid
    private boolean saving;
    // dernière contenance envoyée aux clients
    private long syncedCapacity = -1;

    /**
     * Botania lit une contenance, donne ou prend le mana de l'autre côté, puis seulement appelle receiveMana sans regarder
     * le résultat. Le réseau peut en déplacer moins qu'annoncé (même stock lu par deux bus, énergie déjà dépensée par un
     * autre bassin). La différence est gardée ici : négative, le bassin la reprend au réseau avant de redonner du mana ;
     * positive, il la verse au réseau avant d'en accepter.
     */
    private long ecart;
    // plus grandes valeurs annoncées pendant ce tick, moins ce qui a déjà été pris ou versé
    private long tickAnnonce = Long.MIN_VALUE;
    private long manaAnnonce;
    private long placeAnnoncee;

    public FluixPoolBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    private boolean isOnServer() {
        return this.level != null && !this.level.isClientSide;
    }

    /** Contenance d'un bassin ordinaire : Botania laisse -1 tant que la sienne n'est pas calculée. */
    private int getLocalCapacity() {
        var capacity = super.getMaxMana();
        return capacity < 0 ? getCapacity(((ManaPoolBlock) getBlockState().getBlock()).variant) : capacity;
    }

    /**
     * Ce que le réseau contient (ou peut encore prendre). Botania lit cette valeur puis retire ou verse sans vérifier le
     * résultat ; or AE2 ne déplace que ce que l'énergie du réseau permet de payer. Quand il n'y a pas de quoi payer un
     * bassin entier (la plus grosse opération de Botania), on n'annonce donc que la part payable, sinon une infusion ou
     * une étincelle créerait ou perdrait la différence.
     */
    private long getReachable(IGrid grid, boolean inserting) {
        var storage = grid.getStorageService().getInventory();
        var raw = inserting
                ? storage.insert(ManaKey.KEY, Integer.MAX_VALUE, Actionable.SIMULATE, actionSource)
                : storage.extract(ManaKey.KEY, Integer.MAX_VALUE, Actionable.SIMULATE, actionSource);
        var probe = Math.min(raw, MAX_MANA);

        if (probe <= 0) {
            return 0;
        }

        // même calcul que StorageHelper
        var amountPerOperation = Math.max(1, ManaKey.KEY.getAmountPerOperation());
        var energy = grid.getEnergyService().extractAEPower((double) probe / amountPerOperation, Actionable.SIMULATE,
                PowerMultiplier.CONFIG);
        var affordable = Math.min((long) (energy * amountPerOperation + 0.9), probe);
        return affordable < probe ? affordable : raw;
    }

    private void nouveauTick() {
        var tick = level.getGameTime();
        if (tick != tickAnnonce) {
            tickAnnonce = tick;
            manaAnnonce = 0;
            placeAnnoncee = 0;
        }
    }

    private long annoncerMana(IGrid grid) {
        var disponible = ecart < 0 ? 0 : getReachable(grid, false);
        nouveauTick();
        manaAnnonce = Math.max(manaAnnonce, disponible);
        return disponible;
    }

    private long annoncerPlace(IGrid grid) {
        var place = ecart > 0 ? 0 : Math.min(getReachable(grid, true) - ecart, Integer.MAX_VALUE);
        nouveauTick();
        placeAnnoncee = Math.max(placeAnnoncee, place);
        return place;
    }

    /**
     * Rend au réseau, ou lui reprend, ce qui n'avait pas pu bouger. Appelé à chaque tick, en laissant au réseau de quoi
     * rester allumé.
     */
    void reglerEcart() {
        var grid = ecart == 0 ? null : getMainNode().getGrid();

        if (grid == null) {
            return;
        }

        var parOperation = Math.max(1, ManaKey.KEY.getAmountPerOperation());
        var reste = Math.min(Math.abs(ecart), Integer.MAX_VALUE);
        var reserve = grid.getEnergyService().getIdlePowerUsage() * 4;
        var energie = grid.getEnergyService().extractAEPower(reserve + (double) reste / parOperation,
                Actionable.SIMULATE, PowerMultiplier.CONFIG) - reserve;
        var montant = (int) Math.min(reste, (long) (energie * parOperation));

        if (montant <= 0) {
            return;
        }

        if (ecart < 0) {
            ecart += extract(montant, Actionable.MODULATE);
        } else {
            ecart -= insert(montant, Actionable.MODULATE);
        }
    }

    public long getEcart() {
        return ecart;
    }

    @Override
    public boolean isFull() {
        return ecart > 0 || ecart == 0 && insert(1, Actionable.SIMULATE) == 0;
    }

    @Override
    public void receiveMana(int mana) {
        if (mana > 0) {
            var attendu = Math.min(mana, placeAnnoncee);
            placeAnnoncee -= attendu;
            var rendu = (int) Math.min(mana, Math.max(0, -ecart));
            ecart += rendu;
            var recu = rendu + insert(mana - rendu, Actionable.MODULATE);
            ecart += Math.max(0, attendu - recu);
            setChanged();
        } else if (mana < 0) {
            var attendu = Math.min(-(long) mana, manaAnnonce);
            manaAnnonce -= attendu;
            var pris = extract((int) Math.min(-(long) mana, Integer.MAX_VALUE), Actionable.MODULATE);
            ecart -= Math.max(0, attendu - pris);
            setChanged();
        }
    }

    @Override
    public int getCurrentMana() {
        if (saving || !isOnServer()) {
            return mana.getMana();
        }

        var grid = getMainNode().getGrid();

        // sans réseau, receiveMana ne fait rien : annoncer l'ancienne valeur offrirait du mana au chargement du tronçon
        if (grid == null || !getMainNode().isActive()) {
            return 0;
        }

        return (int) annoncerMana(grid);
    }

    @Override
    public int getMaxMana() {
        if (saving || !isOnServer()) {
            return getLocalCapacity();
        }

        var grid = getMainNode().getGrid();

        if (grid == null) {
            return 0;
        }

        var currentMana = 0L;
        var manaCap = 0L;

        if (getMainNode().isActive()) {
            currentMana = annoncerMana(grid);
            manaCap = currentMana + annoncerPlace(grid);
        }

        if (mana.getMana() != currentMana || syncedCapacity != manaCap) {
            mana.setMana((int) currentMana);
            syncedCapacity = manaCap;
            setChanged();
            markDispatchable();
        }

        return Ints.saturatedCast(manaCap);
    }

    @Override
    public int getAvailableSpaceForMana() {
        if (isOnServer()) {
            var grid = getMainNode().getGrid();

            if (grid == null || !getMainNode().isActive()) {
                return 0;
            }

            // direct : la contenance est bornée à un int, un gros réseau paraîtrait plein
            var space = annoncerPlace(grid);

            if (space > 0) {
                return (int) space;
            }
        }

        return super.getAvailableSpaceForMana();
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        try {
            saving = true;
            super.saveAdditional(tag, registries);
        } finally {
            saving = false;
        }

        if (ecart != 0) {
            tag.putLong("ecart", ecart);
        }

        this.getMainNode().saveToNBT(tag);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ecart = tag.getLong("ecart");
        this.getMainNode().loadFromNBT(tag);
    }

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        var node = this.getMainNode().getNode();
        return node instanceof InWorldGridNode inWorldNode && inWorldNode.isExposedOnSide(dir) ? node : null;
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    @Override
    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    @Override
    public void saveChanges() {
        if (this.level == null) {
            return;
        }

        // Clientside is marked immediately as dirty as there is no queue processing
        // Serverside is only queued once per tick to avoid costly operations
        // TODO: Evaluate if this is still necessary
        if (this.level.isClientSide) {
            this.setChanged();
        } else {
            this.level.blockEntityChanged(this.worldPosition);
            if (!this.setChangedQueued) {
                TickHandler.instance().addCallable(null, this::setChangedAtEndOfTick);
                this.setChangedQueued = true;
            }
        }
    }

    private boolean setChangedQueued = false;

    private void setChangedAtEndOfTick() {
        this.setChanged();
        this.setChangedQueued = false;
    }

    public void onChunkUnloaded() {
        this.getMainNode().destroy();
    }

    public void onReady() {
        this.getMainNode().create(getLevel(), getBlockPos());
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.getMainNode().destroy();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, FluixPoolBlockEntity::onReady);
    }

    public int calculateComparatorLevel() {
        var grid = getMainNode().getGrid();
        long currentMana;
        long freeMana;

        if (grid == null) {
            currentMana = mana.getMana();
            freeMana = Math.max(0, getLocalCapacity() - currentMana);
        } else if (!getMainNode().isActive()) {
            currentMana = 0;
            freeMana = 0;
        } else {
            var storage = grid.getStorageService().getInventory();
            currentMana = storage.extract(ManaKey.KEY, Long.MAX_VALUE, Actionable.SIMULATE, actionSource);
            freeMana = storage.insert(ManaKey.KEY, Long.MAX_VALUE, Actionable.SIMULATE, actionSource);
        }

        if (currentMana == 0) {
            return 0;
        }

        // currentMana / (currentMana + freeMana) * 15
        return (int) Math.ceil(1 / (1 + (double) freeMana / currentMana) * 15.0);
    }

    @Override
    public int insert(int amount, Actionable mode) {
        var grid = getMainNode().getGrid();

        if (amount <= 0 || grid == null || !getMainNode().isActive()) {
            return 0;
        }

        var storage = grid.getStorageService().getInventory();
        var inserted = StorageHelper.poweredInsert(grid.getEnergyService(), storage, ManaKey.KEY, amount, actionSource,
                mode);

        if (inserted != 0 && mode == Actionable.MODULATE) {
            setChanged();
            markDispatchable();
        }

        return Math.toIntExact(inserted);
    }

    @Override
    public int extract(int amount, Actionable mode) {
        var grid = getMainNode().getGrid();

        if (amount <= 0 || grid == null || !getMainNode().isActive()) {
            return 0;
        }

        var storage = grid.getStorageService().getInventory();
        var extracted = StorageHelper.poweredExtraction(grid.getEnergyService(), storage, ManaKey.KEY, amount,
                actionSource, mode);

        if (extracted != 0 && mode == Actionable.MODULATE) {
            setChanged();
            markDispatchable();
        }

        return Math.toIntExact(extracted);
    }
}
