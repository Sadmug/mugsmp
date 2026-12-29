package appbot.ae2;

import java.util.function.BooleanSupplier;

import com.google.common.primitives.Ints;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

import appbot.block.FluixPoolBlockEntity;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaReceiver;

import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.parts.PartHelper;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.core.localization.GuiText;

@SuppressWarnings("UnstableApiUsage")
public class ManaExternalStorageStrategy implements ExternalStorageStrategy {

    private final BlockCapabilityCache<ManaReceiver, Direction> apiCache;
    private final ServerLevel level;
    private final BlockPos partPos;
    private final Direction partSide;

    public ManaExternalStorageStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.apiCache = BlockCapabilityCache.create(BotaniaCapabilities.MANA_RECEIVER,
                level, fromPos, fromSide);
        this.level = level;
        this.partPos = fromPos.relative(fromSide);
        this.partSide = fromSide.getOpposite();
    }

    /** Vrai pour un bus posé sur un bassin de fluix de son propre réseau : ce mana y est déjà compté. */
    private boolean isOwnNetwork(ManaReceiver receiver) {
        if (!(receiver instanceof FluixPoolBlockEntity pool)) {
            return false;
        }

        var part = PartHelper.getPart(level, partPos, partSide);
        var node = part == null ? null : part.getGridNode();
        return node != null && node.getGrid() == pool.getMainNode().getGrid();
    }

    @Nullable
    @Override
    public MEStorage createWrapper(boolean extractableOnly, Runnable injectOrExtractCallback) {
        var receiver = apiCache.getCapability();

        if (receiver == null) {
            // If storage is absent, never query again until the next update.
            return null;
        }

        return new ManaStorageAdapter(receiver, extractableOnly, injectOrExtractCallback,
                () -> isOwnNetwork(receiver));
    }

    private record ManaStorageAdapter(ManaReceiver receiver, boolean extractableOnly, Runnable changeListener,
            BooleanSupplier alreadyCounted) implements MEStorage {
        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (!(what instanceof ManaKey)) {
                return 0;
            }

            var inserted = SafeMana.conv(receiver).insert(Ints.saturatedCast(amount), mode);

            if (inserted > 0 && mode == Actionable.MODULATE) {
                changeListener.run();
            }

            return inserted;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (!(what instanceof ManaKey)) {
                return 0;
            }

            var extracted = SafeMana.conv(receiver).extract(Ints.saturatedCast(amount), mode);

            if (extracted > 0 && mode == Actionable.MODULATE) {
                changeListener.run();
            }

            return extracted;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            if (alreadyCounted.getAsBoolean()) {
                return;
            }

            var currentMana = receiver.getCurrentMana();

            if (extractableOnly) {
                // réglage « n'afficher que l'extractible » du bus de stockage
                currentMana = SafeMana.conv(receiver).extract(currentMana, Actionable.SIMULATE);
            }

            if (currentMana > 0) {
                out.add(ManaKey.KEY, currentMana);
            }
        }

        @Override
        public Component getDescription() {
            return GuiText.ExternalStorage.text(ManaKeyType.TYPE.getDescription());
        }
    }
}
