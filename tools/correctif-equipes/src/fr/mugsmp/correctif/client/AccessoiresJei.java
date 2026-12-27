package fr.mugsmp.correctif.client;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

/** Dit à JEI où se trouve le panneau des accessoires. */
@JeiPlugin
public final class AccessoiresJei implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("mugsmp_correctif", "accessoires");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registre) {
        registre.addGuiContainerHandler(EcranAccessoires.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(EcranAccessoires ecran) {
                return ecran.debords();
            }
        });
    }
}
