package fr.mugsmp.correctif;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/** Point d'entrée : les apparitions par palier, les accessoires et le contour des boss. Tout le reste est dans les mixins. */
@Mod("mugsmp_correctif")
public class MugsmpCorrectif {
    public MugsmpCorrectif() {
        NeoForge.EVENT_BUS.addListener(Apparitions::tirage);
        NeoForge.EVENT_BUS.addListener(Apparitions::arrivee);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Accessoires::clicDroit);
        NeoForge.EVENT_BUS.addListener(Accessoires::tick);
        NeoForge.EVENT_BUS.addListener(Accessoires::depart);
        NeoForge.EVENT_BUS.addListener(BossVisibles::arrivee);
    }
}
