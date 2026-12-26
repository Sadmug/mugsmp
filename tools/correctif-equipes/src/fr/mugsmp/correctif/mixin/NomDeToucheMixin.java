package fr.mugsmp.correctif.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Sophisticated Sorter enregistre une touche qui n'existe pas (code 85). Demander son nom provoque une erreur
 * d'affichage à chaque fois, qui ferme le jeu hors du fil de rendu. Une touche inconnue n'a simplement pas de nom.
 */
@Mixin(targets = "com.mojang.blaze3d.platform.InputConstants$Type")
public abstract class NomDeToucheMixin {
    @Redirect(method = "lambda$static$1", require = 0, at = @At(value = "INVOKE", remap = false,
        target = "Lorg/lwjgl/glfw/GLFW;glfwGetKeyName(II)Ljava/lang/String;"))
    private static String mugsmp$nom(int touche, int code) {
        for (int t = GLFW.GLFW_KEY_SPACE; t <= GLFW.GLFW_KEY_LAST; t++) {
            if (code > 0 && GLFW.glfwGetKeyScancode(t) == code) return GLFW.glfwGetKeyName(touche, code);
        }
        return null;
    }
}
