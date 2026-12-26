package fr.mugsmp.correctif.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Malum prépare une image de la moitié de la fenêtre. Fenêtre réduite pendant le chargement : la moitié de 1
 * vaut 0, et le jeu se ferme (« Window 0x0 size out of bounds »). La bonne taille revient avec la fenêtre.
 */
@Pseudo
@Mixin(targets = "com.sammy.malum.client.renderer.renderpass.ParallelWorldRenderer")
public abstract class FenetreReduiteMalumMixin {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/pipeline/TextureTarget;<init>(IIZZ)V"), index = 0)
    private int mugsmp$largeur(int largeur) {
        return Math.max(1, largeur);
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/pipeline/TextureTarget;<init>(IIZZ)V"), index = 1)
    private int mugsmp$hauteur(int hauteur) {
        return Math.max(1, hauteur);
    }
}
