package appbot.ae2;

import javax.annotation.Nullable;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaItem;
import velrondevs.botania.common.item.ManaMirrorItem;
import velrondevs.botania.registry.BotaniaSounds;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;

@SuppressWarnings("UnstableApiUsage")
public class ManaContainerItemStrategy implements ContainerItemStrategy<ManaKey, ManaItem> {

    /**
     * Le miroir à mana est exclu : il affiche une copie du bassin lié et ne règle la différence que plus tard. Vidé dans
     * un terminal, il donnerait le même mana plusieurs fois. Une pile de plusieurs objets partage un seul compteur : la
     * remplir multiplierait le mana.
     */
    @Nullable
    private static ManaItem find(ItemStack stack) {
        if (stack.getCount() != 1 || stack.getItem() instanceof ManaMirrorItem) {
            return null;
        }

        return stack.getCapability(BotaniaCapabilities.MANA_ITEM);
    }

    @Override
    public @Nullable GenericStack getContainedStack(ItemStack stack) {
        var item = find(stack);

        if (item != null) {
            return new GenericStack(ManaKey.KEY, item.getMana());
        } else {
            return null;
        }
    }

    @Override
    public @Nullable ManaItem findCarriedContext(Player player, AbstractContainerMenu menu) {
        return find(menu.getCarried());
    }

    @Override
    public @Nullable ManaItem findPlayerSlotContext(Player player, int slot) {
        return find(player.getInventory().getItem(slot));
    }

    @Override
    public long extract(ManaItem item, ManaKey what, long amount, Actionable mode) {
        var extracted = (int) Math.max(0, Math.min(amount, item.getMana()));

        if (extracted > 0 && mode == Actionable.MODULATE) {
            item.addMana(-extracted);
        }

        return extracted;
    }

    @Override
    public long insert(ManaItem item, ManaKey what, long amount, Actionable mode) {
        var inserted = (int) Math.max(0, Math.min(amount, item.getMaxMana() - item.getMana()));

        if (inserted > 0 && mode == Actionable.MODULATE) {
            item.addMana(inserted);
        }

        return inserted;
    }

    @Override
    public void playFillSound(Player player, ManaKey what) {
        player.playNotifySound(BotaniaSounds.manaPoolCraft, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    @Override
    public void playEmptySound(Player player, ManaKey what) {
        player.playNotifySound(BotaniaSounds.blackLotus, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    @Override
    public @Nullable GenericStack getExtractableContent(ManaItem item) {
        return new GenericStack(ManaKey.KEY, item.getMana());
    }
}
