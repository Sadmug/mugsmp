package fr.mugsmp.correctif.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Sodium 0.8 a renommé la méthode qui reçoit les sommets en bloc, et Accessories ne fournit que l'ancienne.
 * Un sac à dos équipé faisait donc échouer le dessin à mi-chemin et vidait l'écran des accessoires.
 * Même travail que l'ancienne méthode : lire la position de chaque sommet.
 */
@Pseudo
@Mixin(targets = "io.wispforest.accessories.client.MPOATVConstructingVertexConsumer", remap = false)
public abstract class AccessoiresSodiumMixin {
    public void sodium$push(MemoryStack pile, long adresse, int nombre, VertexFormat format) {
        long taille = format.getVertexSize();
        long place = adresse + format.getOffset(VertexFormatElement.POSITION);
        for (int i = 0; i < nombre; i++, place += taille) {
            ((VertexConsumer) (Object) this).addVertex(
                MemoryUtil.memGetFloat(place), MemoryUtil.memGetFloat(place + 4), MemoryUtil.memGetFloat(place + 8));
        }
    }
}
