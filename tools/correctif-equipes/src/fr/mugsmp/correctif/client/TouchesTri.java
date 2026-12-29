package fr.mugsmp.correctif.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.sighs.sophisticatedsorter.common.SortCriterion;
import com.sighs.sophisticatedsorter.common.SortRequest;
import com.sighs.sophisticatedsorter.common.SortTarget;
import com.sighs.sophisticatedsorter.network.ServerSortPacket;
import com.sighs.sophisticatedsorter.utils.ClientUtils;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.p3pp3rf1y.sophisticatedcore.client.ClientEventHandler;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiSoundHelper;

/**
 * Les touches de tri et de transfert de Sophisticated Core ne marchent que dans ses propres coffres.
 * Ici, elles marchent aussi dans les autres, avec le tri de Sophisticated Sorter et l'ordre choisi sur son bouton.
 */
@EventBusSubscriber(modid = "mugsmp_correctif", value = Dist.CLIENT)
public final class TouchesTri {
    private TouchesTri() {}

    @SubscribeEvent
    static void souris(ScreenEvent.MouseButtonPressed.Pre clic) {
        if (agir(clic.getScreen(), InputConstants.Type.MOUSE.getOrCreate(clic.getButton()), Screen.hasShiftDown())) clic.setCanceled(true);
    }

    @SubscribeEvent
    static void clavier(ScreenEvent.KeyPressed.Pre touche) {
        // On écrit peut-être dans une barre de recherche.
        if (touche.getScreen().getFocused() instanceof EditBox) return;
        if (agir(touche.getScreen(), InputConstants.getKey(touche.getKeyCode(), touche.getScanCode()), Screen.hasShiftDown())) touche.setCanceled(true);
    }

    private static boolean agir(Screen fenetre, InputConstants.Key touche, boolean majuscule) {
        if (!(fenetre instanceof AbstractContainerScreen<?> ecran) || ecran instanceof CreativeModeInventoryScreen
                || ClientUtils.isSophisticatedScreen(ecran)) return false;
        boolean fait = false;
        // La touche de tri n'est « active » que dans les écrans de Sophisticated : on compare la touche elle-même.
        if (!ClientEventHandler.SORT_KEYBIND.isUnbound() && ClientEventHandler.SORT_KEYBIND.getKey().equals(touche)) {
            fait = trier(ecran);
        } else if (ClientEventHandler.isActiveAndMatchesIgnoringShift(ClientEventHandler.TRANSFER_TO_STORAGE_KEYBIND, touche)) {
            fait = transferer(ecran, true, majuscule);
        } else if (ClientEventHandler.isActiveAndMatchesIgnoringShift(ClientEventHandler.TRANSFER_TO_INVENTORY_KEYBIND, touche)) {
            fait = transferer(ecran, false, majuscule);
        }
        if (fait) GuiSoundHelper.playButtonClickSound();
        return fait;
    }

    /** Trie l'inventaire si la souris est dessus, sinon le coffre ouvert. */
    private static boolean trier(AbstractContainerScreen<?> ecran) {
        Slot dessous = ecran.getSlotUnderMouse();
        boolean poches = ecran instanceof InventoryScreen || dessous != null && dessous.container instanceof Inventory;
        if (ClientUtils.isDisabledScreen(ecran) || !poches && !ClientUtils.isValidScreen()) return false;
        PacketDistributor.sendToServer(new ServerSortPacket(new SortRequest(
                SortCriterion.fromWireName(ClientUtils.getSortBy().getSerializedName()),
                poches ? SortTarget.INVENTORY : SortTarget.CONTAINER, ClientUtils.isZhLang())));
        return true;
    }

    /** Sans majuscule : seulement les objets déjà présents de l'autre côté, comme les boutons. */
    private static boolean transferer(AbstractContainerScreen<?> ecran, boolean versCoffre, boolean majuscule) {
        if (ecran instanceof InventoryScreen || !ClientUtils.isValidScreen()) return false;
        ClientUtils.serverTransfer(versCoffre, !majuscule);
        return true;
    }
}
