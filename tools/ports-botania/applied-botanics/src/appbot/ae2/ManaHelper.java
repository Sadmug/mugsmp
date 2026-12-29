package appbot.ae2;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

import com.google.common.primitives.Ints;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import velrondevs.botania.api.mana.ManaCollector;
import velrondevs.botania.api.mana.ManaPool;
import velrondevs.botania.api.mana.ManaReceiver;
import velrondevs.botania.api.mana.spark.ManaSpark;
import velrondevs.botania.api.mana.spark.SparkAttachable;
import velrondevs.botania.common.block.block_entity.AvatarBlockEntity;
import velrondevs.botania.common.block.block_entity.BreweryBlockEntity;
import velrondevs.botania.common.block.block_entity.LifeImbuerBlockEntity;
import velrondevs.botania.common.block.block_entity.RunicAltarBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.PowerGeneratorBlockEntity;

import appeng.api.config.Actionable;

public class ManaHelper {

    /** Place présumée d'un récepteur qui n'annonce pas sa capacité. */
    private static final int UNKNOWN_SPACE = 1000;
    /** Conversion du champ de mana-flux, privée dans Botania. */
    private static final int FE_PER_MANA = 10;

    public static int getCapacity(ManaReceiver receiver) {
        return switch (receiver) {
            case ManaPool pool -> pool.getMaxMana();
            case ManaCollector collector -> collector.getMaxMana();
            case SparkAttachable spark ->
                Ints.saturatedCast((long) receiver.getCurrentMana() + spark.getAvailableSpaceForMana());
            // ceux-là connaissent leur contenance, mais aucune interface de Botania ne la donne
            case RunicAltarBlockEntity altar -> altar.getTargetMana();
            case BreweryBlockEntity brewery -> brewery.getManaCost();
            case LifeImbuerBlockEntity imbuer -> imbuer.getMaxMana();
            case AvatarBlockEntity avatar -> avatar.getMaxMana();
            case PowerGeneratorBlockEntity generator -> PowerGeneratorBlockEntity.MAX_ENERGY / FE_PER_MANA;
            // plein : la capacité est ce qu'il contient (0 donnait une place libre négative, donc du mana créé)
            default -> receiver.isFull() ? receiver.getCurrentMana()
                    : Ints.saturatedCast((long) receiver.getCurrentMana() + UNKNOWN_SPACE);
        };
    }

    /** Place libre, jamais négative. */
    public static int getFreeSpace(ManaReceiver receiver) {
        return receiver.isFull() ? 0 : Math.max(0, getCapacity(receiver) - receiver.getCurrentMana());
    }

    /**
     * Verse au plus la place libre et ne compte que ce que le récepteur a vraiment gardé. Un récepteur plein n'est pas
     * touché : l'enchanteur au repos (besoin de -1) passerait sinon à -1 mana.
     */
    public static int insertMeasured(ManaReceiver receiver, int amount, Actionable mode) {
        amount = Math.min(amount, getFreeSpace(receiver));

        if (amount <= 0) {
            return 0;
        }

        if (mode == Actionable.SIMULATE) {
            return amount;
        }

        var before = receiver.getCurrentMana();
        receiver.receiveMana(amount);
        return Mth.clamp(receiver.getCurrentMana() - before, 0, amount);
    }

    /**
     * Partage à parts égales, puis redistribue ce que les cibles pleines ont refusé. Chaque cible reçoit une offre et
     * répond par ce qu'elle a pris.
     *
     * @return le mana réellement placé
     */
    public static int spread(List<IntUnaryOperator> targets, int amount) {
        var open = new ArrayList<>(targets);
        var left = amount;

        while (left > 0 && !open.isEmpty()) {
            var share = left / open.size();
            var extra = left % open.size();

            for (var it = open.iterator(); it.hasNext();) {
                var offer = share + (extra-- > 0 ? 1 : 0);

                if (offer == 0) {
                    break;
                }

                var taken = Mth.clamp(it.next().applyAsInt(offer), 0, offer);
                left -= taken;

                if (taken == 0) {
                    it.remove();
                }
            }
        }

        return Math.max(0, amount - left);
    }

    /** L'étincelle posée au-dessus d'un bloc, s'il y en a exactement une (règle de Botania). */
    @Nullable
    public static ManaSpark getAttachedSpark(@Nullable Level level, BlockPos pos) {
        if (level == null) {
            return null;
        }

        var sparks = level.getEntitiesOfClass(Entity.class, new AABB(pos.above()), ManaSpark.class::isInstance);
        return sparks.size() == 1 ? (ManaSpark) sparks.getFirst() : null;
    }
}
