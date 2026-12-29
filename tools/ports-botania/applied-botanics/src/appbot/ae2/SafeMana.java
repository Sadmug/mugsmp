package appbot.ae2;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import velrondevs.botania.api.mana.ManaCollector;
import velrondevs.botania.api.mana.ManaPool;
import velrondevs.botania.api.mana.ManaReceiver;
import velrondevs.botania.api.mana.spark.SparkAttachable;

import appeng.api.config.Actionable;

public interface SafeMana {

    int insert(int amount, Actionable mode);

    int extract(int amount, Actionable mode);

    static <R extends ManaReceiver & SparkAttachable> int insertExcess(R be, int amount, Actionable mode) {
        amount = Math.min(amount, be.getAvailableSpaceForMana());

        // un bassin qui n'a pas encore tiqué annonce une capacité de -1
        if (amount <= 0) {
            return 0;
        }

        if (mode == Actionable.MODULATE) {
            be.receiveMana(amount);
        }

        return amount;
    }

    static @Nullable SafeMana conv(@Nullable ManaReceiver be) {
        if (be == null) {
            return null;
        }

        if (be instanceof SafeMana m) {
            return m;
        }

        // Récepteurs qui annoncent leur place : moteur à mana, stockages Sophisticated, Entropinnyum...
        if (be instanceof ManaPool || be instanceof ManaCollector || be instanceof SparkAttachable) {
            return new Measured(be);
        }

        return Fail.make(be);
    }
}

/** Insertion mesurée, sans extraction (on ne sait pas si le récepteur accepte d'être vidé). */
record Measured(ManaReceiver be) implements SafeMana {
    @Override
    public int insert(int amount, Actionable mode) {
        return ManaHelper.insertMeasured(be, amount, mode);
    }

    @Override
    public int extract(int amount, Actionable mode) {
        return 0;
    }
}

class Fail {
    private static final Logger LOGGER = LoggerFactory.getLogger(SafeMana.class);
    private static final Set<String> KNOWN = new HashSet<>();

    static SafeMana make(ManaReceiver be) {
        if (KNOWN.add(be.getClass().getName())) {
            LOGGER.error(
                    "Applied Botanics does not know how to insert and extract Mana out of {} ({}). No extraction will be permitted, and insertions could be lossy.",
                    be,
                    be.getClass().getName());
        }

        return new SafeMana() {
            @Override
            public int insert(int amount, Actionable mode) {
                // Rien ne dit s'il garde le mana ou le fait suivre : on compte tout comme accepté (perte possible,
                // jamais de création), mais au plus la quantité annoncée en simulation.
                amount = Math.min(amount, ManaHelper.getFreeSpace(be));

                if (amount <= 0) {
                    return 0;
                }

                if (mode == Actionable.MODULATE) {
                    be.receiveMana(amount);
                }

                return amount;
            }

            @Override
            public int extract(int amount, Actionable mode) {
                return 0;
            }
        };
    }
}
