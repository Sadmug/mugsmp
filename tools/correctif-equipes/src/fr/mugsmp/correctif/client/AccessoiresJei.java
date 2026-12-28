package fr.mugsmp.correctif.client;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

/** Dit à JEI où se trouve le panneau des accessoires, et lui demande où sont ceux des autres mods. */
@JeiPlugin
public final class AccessoiresJei implements IModPlugin {
    private static IJeiRuntime jei;

    /** Les panneaux posés autour d'un écran, tels que les mods les déclarent à JEI. */
    public static List<Rect2i> zones(Screen ecran) {
        if (jei != null) return jei.getScreenHelper().getGuiExclusionAreas(ecran).toList();
        return ecran instanceof EcranAccessoires accessoires ? accessoires.debords() : List.of();
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        jei = runtime;
    }

    @Override
    public void onRuntimeUnavailable() {
        jei = null;
    }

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
