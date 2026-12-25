package fr.mugsmp.correctif.mixin;

import com.google.common.collect.ImmutableMap;
import net.p3pp3rf1y.sophisticatedcore.settings.StorageSettingsTabControlBase.ISettingsTabFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Sophisticated Core 1.5 a changé addFactory, et Sophisticated Sorter 1.1.1 appelle l'ancienne :
 * le bouton des réglages d'un inventaire déconnectait le joueur. On remet l'ancienne méthode.
 */
@Pseudo
@Mixin(targets = "com.sighs.sophisticatedsorter.client.settings.ContainerSettingsTabControl", remap = false)
public abstract class TrieurReglagesMixin {
    private static void addFactory(ImmutableMap.Builder<String, ISettingsTabFactory<?, ?>> liste, String nom, ISettingsTabFactory<?, ?> onglet) {
        liste.put(nom, onglet);
    }
}
