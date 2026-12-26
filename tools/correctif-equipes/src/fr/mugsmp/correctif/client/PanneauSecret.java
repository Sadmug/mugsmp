package fr.mugsmp.correctif.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Une porte ou une trappe secrète ouverte : la forme du battant, avec l'image du bloc copié. */
public final class PanneauSecret {
    private static final int TAILLE = 8, U = 4, V = 5;

    private PanneauSecret() {}

    public static List<BakedQuad> dessiner(BakedModel battant, BlockState porte, BakedModel copieModele, BlockState copie,
                                           Direction cote, RandomSource hasard, ModelData donnees, RenderType rendu) {
        List<BakedQuad> sortie = new ArrayList<>();
        for (BakedQuad face : battant.getQuads(porte, cote, hasard, ModelData.EMPTY, null)) {
            Direction d = face.getDirection();
            List<BakedQuad> images = new ArrayList<>(copieModele.getQuads(copie, d, hasard, donnees, rendu));
            for (BakedQuad q : copieModele.getQuads(copie, null, hasard, donnees, rendu)) if (q.getDirection() == d) images.add(q);
            boolean pleine = false;
            for (BakedQuad image : images) {
                if (!faceEntiere(image)) continue;
                sortie.add(plaquer(face, image));
                pleine = true;
            }
            if (!pleine && !images.isEmpty()) sortie.add(plaquer(face, copieModele.getParticleIcon(donnees)));
        }
        return sortie;
    }

    private static float lire(int[] s, int sommet, int champ) {
        return Float.intBitsToFloat(s[sommet * TAILLE + champ]);
    }

    private static float carre(int[] s, int a, int b) {
        float somme = 0;
        for (int k = 0; k < 3; k++) { float e = lire(s, b, k) - lire(s, a, k); somme += e * e; }
        return somme;
    }

    static boolean faceEntiere(BakedQuad q) {
        int[] s = q.getVertices();
        return carre(s, 0, 1) > 0.98F && carre(s, 0, 3) > 0.98F;
    }

    /** Chaque coin du battant prend le point de l'image situé en face de lui dans le bloc. */
    static BakedQuad plaquer(BakedQuad face, BakedQuad image) {
        int[] s = face.getVertices().clone(), i = image.getVertices();
        float l1 = carre(i, 0, 1), l3 = carre(i, 0, 3);
        for (int n = 0; n < 4; n++) {
            float a = 0, b = 0;
            for (int k = 0; k < 3; k++) {
                float p = lire(s, n, k) - lire(i, 0, k);
                a += p * (lire(i, 1, k) - lire(i, 0, k));
                b += p * (lire(i, 3, k) - lire(i, 0, k));
            }
            a /= l1;
            b /= l3;
            for (int c = U; c <= V; c++) {
                float o = lire(i, 0, c);
                s[n * TAILLE + c] = Float.floatToRawIntBits(o + a * (lire(i, 1, c) - o) + b * (lire(i, 3, c) - o));
            }
        }
        return new BakedQuad(s, image.getTintIndex(), face.getDirection(), image.getSprite(), face.isShade(), face.hasAmbientOcclusion());
    }

    private static BakedQuad plaquer(BakedQuad face, TextureAtlasSprite image) {
        int[] s = face.getVertices().clone();
        Direction.Axis axe = face.getDirection().getAxis();
        for (int n = 0; n < 4; n++) {
            float x = lire(s, n, 0), y = lire(s, n, 1), z = lire(s, n, 2);
            s[n * TAILLE + U] = Float.floatToRawIntBits(image.getU(axe == Direction.Axis.X ? z : x));
            s[n * TAILLE + V] = Float.floatToRawIntBits(image.getV(axe == Direction.Axis.Y ? z : 1 - y));
        }
        return new BakedQuad(s, -1, face.getDirection(), image, face.isShade(), face.hasAmbientOcclusion());
    }

    public static boolean ouvert(BlockState etat) {
        return (etat.getBlock() instanceof com.bay4lly.secretrooms.server.blocks.SecretDoor
                || etat.getBlock() instanceof com.bay4lly.secretrooms.server.blocks.SecretTrapdoor)
            && etat.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }
}
