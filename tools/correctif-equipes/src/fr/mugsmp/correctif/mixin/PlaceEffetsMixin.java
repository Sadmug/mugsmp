package fr.mugsmp.correctif.mixin;

import fr.mugsmp.correctif.client.AccessoiresJei;
import fr.mugsmp.correctif.client.PlaceEffets;
import fuzs.stylisheffects.api.v1.client.EffectScreenHandler;
import fuzs.stylisheffects.api.v1.client.MobEffectWidgetContext.ScreenSide;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stylish Effects colle les effets au bord du menu, donc par-dessus les panneaux posés à côté
 * (accessoires, attributs, améliorations des sacs). On les place après ces panneaux, que les mods
 * déclarent déjà à JEI, et de l'autre côté du menu s'il n'y a plus la place.
 */
@Mixin(targets = "fuzs.stylisheffects.client.gui.effects.AbstractEffectRenderer", remap = false)
public abstract class PlaceEffetsMixin {
    @Shadow private int availableWidth;
    @Shadow private int availableHeight;
    @Shadow private int startX;
    @Shadow private int startY;
    @Shadow private ScreenSide screenSide;

    @Shadow
    public abstract int getScaledWidth();

    @Inject(method = "setScreenDimensions", at = @At("TAIL"))
    private void mugsmp$aCoteDesPanneaux(Object ecran, int largeur, int hauteur, int x, int y, ScreenSide cote, CallbackInfo retour) {
        if (!(ecran instanceof AbstractContainerScreen<?> menu)) return;
        List<Rect2i> effets = EffectScreenHandler.INSTANCE.getInventoryRenderAreas(menu);
        List<Rect2i> zones = AccessoiresJei.zones(menu).stream()
                .filter(zone -> effets.stream().noneMatch(effet -> mugsmp$memes(zone, effet)))
                .toList();
        int marge = largeur - availableWidth;
        int minimum = getScaledWidth() + 1 + marge;
        int gauche = menu.getGuiLeft();
        int droite = gauche + menu.getXSize();
        PlaceEffets place = null;
        ScreenSide choix = screenSide;
        for (ScreenSide essai : new ScreenSide[] {screenSide, screenSide.inverse()}) {
            PlaceEffets trouvee = essai.right()
                    ? PlaceEffets.droite(droite, startY, availableHeight, minimum, marge, menu.width, zones)
                    : PlaceEffets.gauche(gauche, startY, availableHeight, minimum, marge, zones);
            if (place == null || trouvee.largeur() >= minimum - marge) {
                place = trouvee;
                choix = essai;
            }
            if (place.largeur() >= minimum - marge) break;
        }
        startX = place.depart();
        availableWidth = place.largeur();
        screenSide = choix;
    }

    private static boolean mugsmp$memes(Rect2i a, Rect2i b) {
        return a.getX() == b.getX() && a.getY() == b.getY() && a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight();
    }
}
