package fr.mugsmp.correctif.client;

import com.cappleapple.myhudnotyours.discovery.GenericLayerInterceptor;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * My HUD Not Yours décale un élément de l'interface juste avant son dessin et remet tout en place juste après.
 * Les cœurs (Colorful Hearts, Tinkers) et les effets (Stylish Effects) annulent l'élément d'origine pour dessiner
 * le leur : la remise en place n'arrivait jamais, et le reste de l'interface partait avec eux.
 */
public final class CalquesDeplaces {
    private CalquesDeplaces() {}

    /** Inscrit en tout dernier : Colorful Hearts prend déjà la plus basse priorité, pendant son démarrage. */
    public static void enregistrer(FMLLoadCompleteEvent evenement) {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderGuiLayerEvent.Pre.class, CalquesDeplaces::remettre);
    }

    private static void remettre(RenderGuiLayerEvent.Pre calque) {
        if (!calque.isCanceled()) return;
        // Sans effet si My HUD Not Yours ne suivait pas cet élément, ou l'a annulé lui-même.
        GenericLayerInterceptor.onLayerPost(new RenderGuiLayerEvent.Post(
                calque.getGuiGraphics(), calque.getPartialTick(), calque.getName(), calque.getLayer()));
    }
}
