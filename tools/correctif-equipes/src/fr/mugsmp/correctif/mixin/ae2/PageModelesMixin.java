package fr.mugsmp.correctif.mixin.ae2;

import appeng.client.gui.TextOverride;
import appeng.client.gui.style.Text;
import com.extendedae_plus.api.IExPatternPage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fournisseur étendu : le numéro de la page ne s'affichait qu'en chinois, les modèles semblaient disparaître. */
@Pseudo
@Mixin(targets = "appeng.client.gui.AEBaseScreen", priority = 1500, remap = false)
public abstract class PageModelesMixin extends Screen {
    private PageModelesMixin(Component titre) {
        super(titre);
    }

    @Inject(method = "drawText", at = @At("TAIL"))
    private void mugsmp$numeroDePage(GuiGraphics dessin, Text texte, TextOverride autre, CallbackInfo ci) {
        if (!((Object) this instanceof IExPatternPage pages) || pages.eap$getMaxPage() <= 1) return;
        if (!(texte.getText().getContents() instanceof TranslatableContents cle) || !cle.getKey().equals("gui.ae2.Patterns")) return;
        String page = (pages.eap$getCurrentPage() + 1) + "/" + pages.eap$getMaxPage();
        dessin.drawString(font, page, 168 - font.width(page), 31, 0x413f54, false);
    }
}
