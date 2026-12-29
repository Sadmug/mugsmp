package fr.mugsmp.correctif;

import fr.mugsmp.correctif.client.CalquesDeplaces;
import fr.mugsmp.correctif.client.EcranAccessoires;
import fr.mugsmp.correctif.client.MessagesChinois;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/** Point d'entrée : les apparitions par palier, les accessoires, le contour des boss et le carnet des grottes. Tout le reste est dans les mixins. */
@Mod("mugsmp_correctif")
public class MugsmpCorrectif {
    public MugsmpCorrectif(IEventBus bus) {
        MenuAccessoires.MENUS.register(bus);
        if (FMLEnvironment.dist.isClient()) {
            bus.addListener(EcranAccessoires::enregistrer);
            bus.addListener(CalquesDeplaces::enregistrer);
            NeoForge.EVENT_BUS.addListener(MessagesChinois::message);
            NeoForge.EVENT_BUS.addListener(MessagesChinois::infobulle);
        }
        NeoForge.EVENT_BUS.addListener(Apparitions::tirage);
        NeoForge.EVENT_BUS.addListener(Apparitions::arrivee);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Accessoires::clicDroit);
        NeoForge.EVENT_BUS.addListener(Accessoires::tick);
        NeoForge.EVENT_BUS.addListener(Accessoires::depart);
        NeoForge.EVENT_BUS.addListener(MenuAccessoires::tick);
        NeoForge.EVENT_BUS.addListener(BossVisibles::arrivee);
        NeoForge.EVENT_BUS.addListener(CarnetGrottes::renaissance);
    }
}
