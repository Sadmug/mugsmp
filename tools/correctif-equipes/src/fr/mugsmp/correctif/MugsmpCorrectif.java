package fr.mugsmp.correctif;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/** Point d'entrée : les apparitions par palier. Tout le reste est dans les mixins. */
@Mod("mugsmp_correctif")
public class MugsmpCorrectif {
    public MugsmpCorrectif() {
        NeoForge.EVENT_BUS.addListener(Apparitions::tirage);
        NeoForge.EVENT_BUS.addListener(Apparitions::arrivee);
    }
}
