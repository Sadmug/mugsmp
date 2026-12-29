package appbot.mixins;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import appbot.ae2.ManaHelper;
import appbot.ae2.SafeMana;
import velrondevs.botania.api.mana.ManaReceiver;
import velrondevs.botania.common.block.block_entity.*;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.ManaSplitterBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.ManaSpreaderBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.PowerGeneratorBlockEntity;
import velrondevs.botania.common.block.mana.ManaVoidBlock;
import velrondevs.botania.module.botaniaextras.block.DendricSuffuserBlockEntity;

import appeng.api.config.Actionable;

@Mixin(value = ManaPoolBlockEntity.class, remap = false)
class Pool implements SafeMana {
    @Override
    public int insert(int amount, Actionable mode) {
        var be = (ManaPoolBlockEntity) (Object) this;
        return SafeMana.insertExcess(be, amount, mode);
    }

    @Override
    public int extract(int amount, Actionable mode) {
        var be = (ManaPoolBlockEntity) (Object) this;
        amount = Math.min(amount, be.getCurrentMana());

        if (amount <= 0) {
            return 0;
        }

        if (mode == Actionable.MODULATE) {
            be.receiveMana(-amount);
        }

        return amount;
    }
}

@Mixin(value = TerrestrialAgglomerationPlateBlockEntity.class, remap = false)
class TAPBE implements SafeMana {
    @Override
    public int insert(int amount, Actionable mode) {
        var be = (TerrestrialAgglomerationPlateBlockEntity) (Object) this;
        return SafeMana.insertExcess(be, amount, mode);
    }

    @Override
    public int extract(int amount, Actionable mode) {
        // be.receiveMana(-Math.min(amount, old));
        return 0;
    }
}

@Mixin(value = { ManaSpreaderBlockEntity.class, PowerGeneratorBlockEntity.class, LifeImbuerBlockEntity.class,
        RunicAltarBlockEntity.class, AvatarBlockEntity.class, BreweryBlockEntity.class,
        ManaEnchanterBlockEntity.class, DendricSuffuserBlockEntity.class }, remap = false)
class ClampedAboveInsertOnly implements SafeMana {
    @Override
    public int insert(int amount, Actionable mode) {
        return ManaHelper.insertMeasured((ManaReceiver) this, amount, mode);
    }

    @Override
    public int extract(int amount, Actionable mode) {
        return 0;
    }
}

/** Le vide à mana accepte tout et ne garde rien : c'est son rôle. */
@Mixin(value = ManaVoidBlock.ManaReceiverImpl.class, remap = false)
class FullPassthroughInsertOnly implements SafeMana {
    @Override
    public int insert(int amount, Actionable mode) {
        var be = (ManaReceiver) this;

        if (amount <= 0 || be.isFull()) {
            return 0;
        }

        if (mode == Actionable.SIMULATE) {
            return Math.min(amount, ManaHelper.getFreeSpace(be));
        }

        be.receiveMana(amount);
        return amount;
    }

    @Override
    public int extract(int amount, Actionable mode) {
        return 0;
    }
}

/**
 * Le répartiteur divise le mana entre ses bassins sans rien garder : le reste de la division et le trop-plein d'un
 * bassin presque plein disparaissaient. On verse ici directement dans les bassins et on compte ce qu'ils prennent.
 */
@Mixin(value = ManaSplitterBlockEntity.class, remap = false)
class Splitter implements SafeMana {
    @Shadow
    @Final
    private List<ManaReceiver> validPools;

    @Override
    public int insert(int amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }

        // copie : verser dans un bassin peut prévenir les voisins et changer la liste
        var pools = List.copyOf(this.validPools);

        if (mode == Actionable.MODULATE) {
            var targets = new ArrayList<IntUnaryOperator>(pools.size());

            for (var pool : pools) {
                targets.add(offer -> SafeMana.conv(pool).insert(offer, Actionable.MODULATE));
            }

            return ManaHelper.spread(targets, amount);
        }

        // même débit annoncé que l'original, mais la place d'un seul bassin : plusieurs bassins de fluix peuvent
        // partager le même réseau
        var wanted = Math.min(amount, ManaHelper.getFreeSpace((ManaReceiver) this));
        var space = 0;

        for (var pool : pools) {
            space = Math.max(space, SafeMana.conv(pool).insert(wanted, Actionable.SIMULATE));
        }

        return space;
    }

    @Override
    public int extract(int amount, Actionable mode) {
        return 0;
    }
}
