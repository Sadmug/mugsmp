package fr.mugsmp.correctif.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;

/** Quand cacher les boutons de tri de Sophisticated Inventory Interactions. */
public final class TriEnDouble {
    private static final int BOUTON = 12;
    private static final int CASE = 16;

    private TriEnDouble() {}

    /** Sophisticated Sorter a déjà posé ses boutons sur cet écran. */
    public static boolean dejaLa(AbstractContainerScreen<?> ecran) {
        return ecran.children().stream()
                .anyMatch(element -> element.getClass().getName().startsWith("com.sighs.sophisticatedsorter."));
    }

    /** Le bouton posé à cet endroit de l'écran recouvrirait une case. */
    public static boolean surUneCase(AbstractContainerScreen<?> ecran, int x, int y) {
        if (ecran instanceof StorageScreenBase<?>) return false;
        for (Slot place : ecran.getMenu().slots) {
            if (place.isActive() && touche(x - ecran.getGuiLeft(), y - ecran.getGuiTop(), place.x, place.y)) return true;
        }
        return false;
    }

    static boolean touche(int x, int y, int caseX, int caseY) {
        return x < caseX + CASE && x + BOUTON > caseX && y < caseY + CASE && y + BOUTON > caseY;
    }
}
