package fr.mugsmp.correctif.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Agrandit le titre du menu. Minecraft le dessine dans une zone de taille fixe :
 * MUGSMP et SEASON 03 n'y tiennent l'un sous l'autre qu'en petit. On agrandit le
 * tout depuis le milieu du haut, donc il reste centré. Au-delà de 1.5, il
 * toucherait les boutons sur une petite fenêtre.
 */
@Mixin(value = LogoRenderer.class, remap = false)
public abstract class TitreMixin {
    @Unique
    private static final float MUGSMP_TAILLE = 1.4F;

    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("HEAD"))
    private void mugsmp$agrandir(GuiGraphics dessin, int largeur, float opacite, int haut, CallbackInfo info) {
        dessin.pose().pushPose();
        dessin.pose().translate(largeur / 2, haut, 0.0F);
        dessin.pose().scale(MUGSMP_TAILLE, MUGSMP_TAILLE, 1.0F);
        dessin.pose().translate(-(largeur / 2), -haut, 0.0F);
    }

    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("RETURN"))
    private void mugsmp$remettre(GuiGraphics dessin, int largeur, float opacite, int haut, CallbackInfo info) {
        dessin.pose().popPose();
    }
}
