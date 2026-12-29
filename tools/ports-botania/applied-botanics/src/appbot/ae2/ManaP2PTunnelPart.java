package appbot.ae2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.IntUnaryOperator;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import appbot.AppliedBotanics;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaPool;
import velrondevs.botania.api.mana.ManaReceiver;
import velrondevs.botania.api.mana.spark.ManaSpark;
import velrondevs.botania.api.mana.spark.SparkAttachable;

import appeng.api.config.Actionable;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.items.parts.PartModels;
import appeng.parts.p2p.CapabilityP2PTunnelPart;
import appeng.parts.p2p.P2PModels;

public class ManaP2PTunnelPart extends CapabilityP2PTunnelPart<ManaP2PTunnelPart, ManaReceiver> {

    private static final P2PModels MODELS = new P2PModels(AppliedBotanics.id("part/mana_p2p_tunnel"));
    private final SparkAttachable sparkAttachable = new P2PSparkAttachable();

    public ManaP2PTunnelPart(IPartItem<?> partItem) {
        super(partItem, BotaniaCapabilities.MANA_RECEIVER);
        inputHandler = new InputHandler();
        emptyHandler = new EmptyHandler();
    }

    @PartModels
    public static List<IPartModel> getModels() {
        return MODELS.getModels();
    }

    @Override
    public IPartModel getStaticModels() {
        return MODELS.getModel(this.isPowered(), this.isActive());
    }

    @Nullable
    public SparkAttachable getSparkAttachable() {
        return isOutput() ? null : sparkAttachable;
    }

    /**
     * Propose le mana aux sorties. En simulation, la réponse est la plus grande place d'une seule sortie et jamais la
     * somme : plusieurs sorties peuvent mener au même stock (bassins de fluix d'un même réseau, second tunnel, bus de
     * stockage), et une étincelle retire à sa source tout ce qu'on lui annonce.
     */
    private int offer(int amount, Actionable mode) {
        var inserted = 0;

        for (var output : getOutputs()) {
            if (inserted >= amount) {
                break;
            }

            try (var guard = output.getAdjacentCapability()) {
                // même règle que receiveMana, sinon la place d'un avatar vide serait annoncée puis refusée
                if (!guard.get().canReceiveManaFromBursts()) {
                    continue;
                }

                var receiver = SafeMana.conv(guard.get());
                inserted = mode == Actionable.SIMULATE
                        ? Math.max(inserted, receiver.insert(amount, mode))
                        : inserted + receiver.insert(amount - inserted, mode);
            }
        }

        return inserted;
    }

    private class P2PSparkAttachable implements SparkAttachable {

        @Override
        public boolean canAttachSpark(ItemStack stack) {
            return true;
        }

        @Override
        public int getAvailableSpaceForMana() {
            // la place libre, pas la contenance : l'étincelle retire du mana sans vérifier ce qui est arrivé
            return offer(Integer.MAX_VALUE, Actionable.SIMULATE);
        }

        @Override
        public @Nullable ManaSpark getAttachedSpark() {
            return ManaHelper.getAttachedSpark(getLevel(), getHost().getLocation().getPos());
        }

        @Override
        public boolean areIncomingTranfersDone() {
            return offer(1, Actionable.SIMULATE) == 0;
        }
    }

    private class InputHandler implements ManaReceiver, ManaPool, SafeMana {

        @Override
        public Level getManaReceiverLevel() {
            return getLevel();
        }

        @Override
        public BlockPos getManaReceiverPos() {
            return getHost().getLocation().getPos();
        }

        @Override
        public int getCurrentMana() {
            return 0;
        }

        @Override
        public boolean isFull() {
            return offer(1, Actionable.SIMULATE) == 0;
        }

        @Override
        public void receiveMana(int mana) {
            if (mana <= 0) {
                // if mana < 0, they're getting free mana...
                return;
            }

            var outputs = getOutputStream()
                    .filter(part -> {
                        try (var guard = part.getAdjacentCapability()) {
                            var receiver = guard.get();
                            return receiver.canReceiveManaFromBursts() && !receiver.isFull();
                        }
                    })
                    .collect(Collectors.toList());

            if (outputs.isEmpty()) {
                return;
            }

            Collections.shuffle(outputs);

            // à parts égales, puis ce qu'une sortie presque pleine refuse repart vers les autres
            var targets = new ArrayList<IntUnaryOperator>(outputs.size());

            for (var output : outputs) {
                targets.add(amount -> {
                    try (var guard = output.getAdjacentCapability()) {
                        return SafeMana.conv(guard.get()).insert(amount, Actionable.MODULATE);
                    }
                });
            }

            ManaHelper.spread(targets, mana);

            // après le partage : l'énergie prise ici manquerait à un bassin de fluix du même réseau
            deductTransportCost(mana / 100, ManaKeyType.TYPE);
        }

        @Override
        public boolean canReceiveManaFromBursts() {
            for (var output : getOutputs()) {
                try (var guard = output.getAdjacentCapability()) {
                    var result = guard.get();

                    if (result.canReceiveManaFromBursts()) {
                        return true;
                    }
                }
            }

            return false;
        }

        @Override
        public boolean isOutputtingPower() {
            return false;
        }

        @Override
        public int getMaxMana() {
            // le tunnel affiche toujours 0 mana : sa contenance est donc la place qu'il annonce
            return offer(Integer.MAX_VALUE, Actionable.SIMULATE);
        }

        @Override
        public Optional<DyeColor> getColor() {
            return Optional.of(DyeColor.PURPLE);
        }

        @Override
        public void setColor(Optional<DyeColor> color) {
        }

        @Override
        public int insert(int amount, Actionable mode) {
            return offer(amount, mode);
        }

        @Override
        public int extract(int amount, Actionable mode) {
            return 0;
        }
    }

    private class EmptyHandler implements ManaReceiver, SafeMana {

        @Override
        public Level getManaReceiverLevel() {
            return getLevel();
        }

        @Override
        public BlockPos getManaReceiverPos() {
            return getHost().getLocation().getPos();
        }

        @Override
        public int getCurrentMana() {
            return 0;
        }

        @Override
        public boolean isFull() {
            return true;
        }

        @Override
        public void receiveMana(int mana) {
        }

        @Override
        public boolean canReceiveManaFromBursts() {
            return false;
        }

        @Override
        public int insert(int amount, Actionable mode) {
            return 0;
        }

        @Override
        public int extract(int amount, Actionable mode) {
            return 0;
        }
    }
}
