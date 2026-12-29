package appbot.botania;

import java.util.ArrayList;
import java.util.List;

import com.google.common.primitives.Ints;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import velrondevs.botania.api.corporea.CorporeaNode;
import velrondevs.botania.api.corporea.CorporeaRequest;
import velrondevs.botania.api.corporea.CorporeaSpark;
import velrondevs.botania.common.block.block_entity.corporea.CorporeaIndexBlockEntity;
import velrondevs.botania.common.impl.corporea.AbstractCorporeaNode;

import appeng.api.AECapabilities;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;

public class MECorporeaNode extends AbstractCorporeaNode {

    /**
     * Objets rendus par demande, au plus : la limite que Botania met à son index. Une demande sans limite (-1) viderait
     * sinon le réseau en autant d'entités que de piles.
     */
    private static final int MAX_EXTRACTED = CorporeaIndexBlockEntity.MAX_REQUEST;
    /**
     * Objets annoncés par demande, au plus. Botania additionne tous les inventaires dans un int : la marge évite qu'un
     * réseau presque infini fasse passer le total en négatif.
     */
    private static final int MAX_FOUND = 1_000_000_000;

    private final MEStorage storage;

    public MECorporeaNode(Level level, BlockPos pos, CorporeaSpark spark, MEStorage storage) {
        super(level, pos, spark);
        this.storage = storage;
    }

    @Nullable
    public static CorporeaNode getNode(Level level, CorporeaSpark spark) {
        var accessor = level.getCapability(AECapabilities.ME_STORAGE, spark.getAttachPos(), Direction.UP);

        if (accessor != null) {
            return new MECorporeaNode(level, spark.getAttachPos(), spark, accessor);
        }

        return null;
    }

    @Override
    public List<ItemStack> countItems(CorporeaRequest request) {
        return work(request, false);
    }

    @Override
    public List<ItemStack> extractItems(CorporeaRequest request) {
        return work(request, true);
    }

    protected List<ItemStack> work(CorporeaRequest request, boolean execute) {
        var list = new ArrayList<ItemStack>();
        IActionSource source;

        if (request.getEntity() instanceof Player player) {
            source = IActionSource.ofPlayer(player);
        } else {
            source = IActionSource.empty();
        }

        if (storage == null) {
            return list;
        }

        for (var entry : storage.getAvailableStacks()) {
            var amount = Ints.saturatedCast(entry.getLongValue());

            if (amount <= 0 || !(entry.getKey() instanceof AEItemKey itemKey)) {
                continue;
            }

            var stack = itemKey.toStack();

            if (!request.getMatcher().test(stack)) {
                continue;
            }

            var found = Math.min(amount, Math.max(0, MAX_FOUND - request.getFound()));
            request.trackFound(found);
            var needed = request.getStillNeeded() == -1 ? Integer.MAX_VALUE : request.getStillNeeded();

            if (!execute) {
                var counted = Math.min(found, needed);

                if (counted > 0) {
                    request.trackSatisfied(counted);
                    // une seule pile, comme Botania : le cristal recompte chaque seconde, et une cellule infinie en
                    // ferait 33 millions
                    list.add(itemKey.toStack(counted));
                }

                continue;
            }

            var remainder = Math.min(Math.min(amount, needed), MAX_EXTRACTED - request.getExtracted());

            if (remainder > 0 && !getSpark().isCreative()) {
                remainder = (int) storage.extract(itemKey, remainder, Actionable.MODULATE, source);
            }

            if (remainder <= 0) {
                continue;
            }

            // après l'extraction : ce que le réseau a refusé reste à trouver ailleurs
            request.trackSatisfied(remainder);
            request.trackExtracted(remainder);
            getSpark().onItemExtracted(stack);

            while (remainder > 0) {
                var taken = Math.min(remainder, stack.getMaxStackSize());
                remainder -= taken;
                list.add(itemKey.toStack(taken));
            }
        }

        return list;
    }
}
