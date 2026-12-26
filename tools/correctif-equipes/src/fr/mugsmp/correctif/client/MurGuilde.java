package fr.mugsmp.correctif.client;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Les feuilles accrochées sur les blocs de la guilde. guilde.js (serveur)
 * envoie les murs et les affiches de ce joueur ; elles sont dessinées par-dessus
 * les blocs, qui ne changent pas. Les textures viennent du jeu. Chaque boss est
 * photographié une seule fois : le mur ne dessine pas des dizaines de modèles.
 */
@EventBusSubscriber(modid = "mugsmp_correctif", value = Dist.CLIENT)
public final class MurGuilde {
    private static final Logger JOURNAL = LoggerFactory.getLogger("MugSMP Correctif");
    private static final ResourceLocation PARCHEMIN = ResourceLocation.withDefaultNamespace("textures/map/map_background.png");
    private static final int ENCRE = 0xFF3B2712;
    private static final int ENCRE_PALE = 0xFF7A5C38;
    private static final int ROUGE = 0xFF9C1C1C;
    /** Distances de dessin, en blocs : la feuille, puis ce qui est écrit dessus. */
    private static final double LOIN = 64;
    private static final double LISIBLE = 24;
    /** Une feuille mesure 66 x 86 unités, et un bloc 100. */
    private static final float DEMI_LARGEUR = 33F;
    private static final float DEMI_HAUTEUR = 43F;
    /** Longueur de la pointe d'un fanion. */
    private static final float POINTE = 14F;
    /** Place à garder pour une feuille, en blocs : elle peut être penchée ou en fanion. */
    private static final float PLACE_LARGEUR = 0.74F;
    private static final float PLACE_HAUTEUR = 1.02F;
    private static final float TAILLE_MAX = 1.35F;
    /** Au plus 3 x 3 feuilles par bloc, sinon plus rien n'est lisible. */
    private static final int SERRE = 3;

    static final class Feuille {
        String id;
        String nom;
        String icone;
        int prime;
        /** Boss qui ouvre un palier : sa feuille est un fanion, plus grande que les autres. */
        boolean requis;
        /** libre, prise ou vaincue. */
        String etat;
        private transient ItemStack pile;

        ItemStack pile() {
            if (this.pile == null) this.pile = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(this.icone)));
            return this.pile;
        }
    }

    static final class Donnees {
        String[] murs;
        Feuille[] affiches;
    }

    private record Mur(String dimension, BlockPos bas, BlockPos haut, List<Direction> faces, AABB boite) {
        /** "dimension x1 y1 z1 x2 y2 z2 face" ; les murs d'avant n'ont pas de face. */
        static Mur lire(String texte) {
            String[] m = texte.split(" ");
            BlockPos bas = new BlockPos(Integer.parseInt(m[1]), Integer.parseInt(m[2]), Integer.parseInt(m[3]));
            BlockPos haut = new BlockPos(Integer.parseInt(m[4]), Integer.parseInt(m[5]), Integer.parseInt(m[6]));
            Direction face = m.length > 7 ? Direction.byName(m[7]) : null;
            boolean platX = bas.getX() == haut.getX();
            boolean platZ = bas.getZ() == haut.getZ();
            List<Direction> faces;
            if (face != null && face.getAxis().isHorizontal()) faces = List.of(face);
            else if (platZ && !platX) faces = List.of(Direction.NORTH, Direction.SOUTH);
            else if (platX && !platZ) faces = List.of(Direction.EAST, Direction.WEST);
            else faces = List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
            return new Mur(m[0], bas, haut, faces, AABB.encapsulatingFullBlocks(bas, haut).inflate(0.5));
        }

        boolean contient(BlockPos p) {
            return p.getX() >= this.bas.getX() && p.getX() <= this.haut.getX() && p.getY() >= this.bas.getY()
                && p.getY() <= this.haut.getY() && p.getZ() >= this.bas.getZ() && p.getZ() <= this.haut.getZ();
        }
    }

    /** Une feuille à sa place : son centre dans le mur, sa face, la distance jusqu'à la surface, son angle. */
    private record Place(Feuille feuille, Vec3 centre, Direction face, float fond, float angle, float echelle, int lumiere) {
    }

    private static List<Mur> murs = List.of();
    private static Feuille[] feuilles = {};
    private static List<List<Place>> places = List.of();
    private static ClientLevel monde;
    private static long prochain;
    private static boolean panne;

    /** Portrait imprimé d'un boss. Sans texture, la feuille montre son objet. */
    private record Image(ResourceLocation texture, float u1, float v1, float u2, float v2, float x, float y) {
    }

    private static final Image SANS_IMAGE = new Image(null, 0, 0, 0, 0, 0, 0);
    private static final int COTE_PHOTO = 256;
    /** Temps entre deux photos, en millisecondes : charger un modèle prend un instant. */
    private static final long POSE = 150;
    private static final Map<String, Image> images = new HashMap<>();
    private static long prochainePhoto;

    private MurGuilde() {
    }

    /** Appelé par le script client à chaque changement. */
    public static void recevoir(String json) {
        Minecraft.getInstance().execute(() -> {
            try {
                Donnees recues = new Gson().fromJson(json, Donnees.class);
                murs = Arrays.stream(recues.murs).map(Mur::lire).toList();
                feuilles = recues.affiches;
                prochain = 0;
            } catch (RuntimeException erreur) {
                couper(erreur);
            }
        });
    }

    @SubscribeEvent
    static void deconnexion(ClientPlayerNetworkEvent.LoggingOut event) {
        murs = List.of();
        feuilles = new Feuille[0];
        places = List.of();
        monde = null;
        for (Image image : images.values()) {
            if (image.texture() != null) Minecraft.getInstance().getTextureManager().release(image.texture());
        }
        images.clear();
    }

    /** Entre deux images du jeu : la photo d'un boss dont la feuille est proche. */
    @SubscribeEvent
    static void photographier(RenderFrameEvent.Pre event) {
        Minecraft jeu = Minecraft.getInstance();
        if (panne || places.isEmpty() || jeu.level == null || jeu.level != monde || jeu.player == null) return;
        long temps = System.nanoTime() / 1_000_000L;
        if (temps < prochainePhoto) return;
        for (int i = 0; i < places.size(); i++) {
            if (places.get(i).isEmpty() || murs.get(i).boite().distanceToSqr(jeu.player.position()) > LISIBLE * LISIBLE) continue;
            for (Place p : places.get(i)) {
                String id = p.feuille().id;
                if (images.containsKey(id)) continue;
                images.put(id, SANS_IMAGE);
                Portrait portrait = new Portrait(id);
                portrait.charger();
                Portrait.Photo photo = portrait.photo(COTE_PHOTO);
                if (photo != null) images.put(id, imprimer(jeu, id, photo));
                prochainePhoto = System.nanoTime() / 1_000_000L + POSE;
                return;
            }
        }
    }

    private static Image imprimer(Minecraft jeu, String id, Portrait.Photo photo) {
        DynamicTexture texture = new DynamicTexture(photo.image());
        texture.setFilter(true, false);
        ResourceLocation nom = ResourceLocation.fromNamespaceAndPath("mugsmp_correctif", "guilde/" + id.replace(':', '/'));
        jeu.getTextureManager().register(nom, texture);
        float c = COTE_PHOTO;
        // La plus grande taille qui tient entre « RECHERCHÉ » et le nom.
        float echelle = Math.min(50F / photo.l(), 41F / photo.h());
        return new Image(nom, photo.x() / c, photo.y() / c, (photo.x() + photo.l()) / c, (photo.y() + photo.h()) / c,
            photo.l() * echelle / 2F, photo.h() * echelle / 2F);
    }

    private static void couper(Throwable erreur) {
        panne = true;
        JOURNAL.warn("Feuilles de la guilde indisponibles", erreur);
    }

    @SubscribeEvent
    static void dessiner(RenderLevelStageEvent event) {
        if (panne || murs.isEmpty() || feuilles.length == 0 || event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft jeu = Minecraft.getInstance();
        if (jeu.level == null) return;
        Vec3 oeil = event.getCamera().getPosition();
        // Les blocs et la lumière peuvent changer : tout est replacé chaque seconde.
        long temps = System.nanoTime() / 1_000_000L;
        try {
            if (monde != jeu.level || prochain == 0 || temps >= prochain) {
                monde = jeu.level;
                prochain = temps + 1000;
                placer(jeu.level, oeil);
            }
            MultiBufferSource.BufferSource encre = jeu.renderBuffers().bufferSource();
            boolean dessine = false;
            for (int i = 0; i < places.size(); i++) {
                List<Place> liste = places.get(i);
                if (liste.isEmpty() || !event.getFrustum().isVisible(murs.get(i).boite())) continue;
                dessine = true;
                boolean lisible = murs.get(i).boite().distanceToSqr(oeil) < LISIBLE * LISIBLE;
                // Par couche et pas par feuille : bien moins de changements de texture.
                couche(liste, oeil, (pile, p) -> ombre(pile, p, encre));
                couche(liste, oeil, (pile, p) -> papier(pile, p, encre, -1));
                if (!lisible) continue;
                couche(liste, oeil, (pile, p) -> vitrine(pile, p, encre));
                couche(liste, oeil, (pile, p) -> objet(pile, p, encre, jeu));
                couche(liste, oeil, (pile, p) -> tampon(pile, p, encre, jeu.font));
                couche(liste, oeil, (pile, p) -> texte(pile, p, encre, jeu.font));
            }
            if (dessine) encre.endBatch();
        } catch (Exception | LinkageError erreur) {
            couper(erreur);
        }
    }

    // --- Où va chaque feuille

    private static void placer(ClientLevel level, Vec3 oeil) {
        String dimension = level.dimension().location().toString();
        List<List<Place>> tout = new ArrayList<>();
        for (Mur mur : murs) {
            List<Place> liste = new ArrayList<>();
            if (mur.dimension().equals(dimension) && mur.boite().distanceToSqr(oeil) < LOIN * LOIN) {
                for (Direction face : mur.faces()) accrocher(level, mur, face, liste);
            }
            tout.add(liste);
        }
        places = tout;
    }

    private static void accrocher(ClientLevel level, Mur mur, Direction face, List<Place> liste) {
        List<BlockPos> blocs = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(mur.bas(), mur.haut())) {
            BlockPos devant = p.relative(face);
            if (mur.contient(devant) || level.getBlockState(p).getShape(level, p).isEmpty()) continue;
            if (level.getBlockState(devant).isFaceSturdy(level, devant, face.getOpposite())) continue;
            blocs.add(p.immutable());
        }
        if (blocs.isEmpty()) return;
        // Mur plein : les feuilles s'éparpillent sur toute sa surface. Mur à trous,
        // en partie couvert ou irrégulier : elles restent chacune sur un bloc.
        Direction droite = face.getCounterClockWise();
        int large = 1 + (droite.getAxis() == Direction.Axis.X ? mur.haut().getX() - mur.bas().getX() : mur.haut().getZ() - mur.bas().getZ());
        int haut = 1 + mur.haut().getY() - mur.bas().getY();
        if (blocs.size() == large * haut) eparpiller(level, blocs, face, droite, large, haut, liste);
        else parBloc(level, blocs, face, liste);
    }

    private static double bord(ClientLevel level, BlockPos bloc, Direction face) {
        VoxelShape forme = level.getBlockState(bloc).getShape(level, bloc);
        return face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? forme.max(face.getAxis()) : 1 - forme.min(face.getAxis());
    }

    private static int lumiere(ClientLevel level, BlockPos bloc, Direction face, double bord) {
        return LevelRenderer.getLightColor(level, bord < 0.99 ? bloc : bloc.relative(face));
    }

    private static void eparpiller(ClientLevel level, List<BlockPos> blocs, Direction face, Direction droite, int large, int haut, List<Place> liste) {
        // Des cases en réserve : quand une feuille s'en va, les autres ne bougent pas.
        int cases = (feuilles.length + 3) / 4 * 4;
        float l = large - 0.1F;
        float h = haut - 0.1F;
        int rangs = 1;
        float taille = 0;
        for (int r = 1; r <= cases; r++) {
            float t = Math.min(l / ((cases + r - 1) / r) / PLACE_LARGEUR, h / r / PLACE_HAUTEUR);
            if (t > taille) {
                taille = t;
                rangs = r;
            }
        }
        taille = Math.min(taille, TAILLE_MAX);
        int colonnes = (cases + rangs - 1) / rangs;
        float caseL = l / colonnes;
        float caseH = h / rangs;
        double bord = 0;
        double milieuX = 0;
        double milieuY = 0;
        double milieuZ = 0;
        for (BlockPos b : blocs) {
            bord = Math.max(bord, bord(level, b, face));
            milieuX += (b.getX() + 0.5) / blocs.size();
            milieuY += (b.getY() + 0.5) / blocs.size();
            milieuZ += (b.getZ() + 0.5) / blocs.size();
        }
        boolean[] pris = new boolean[colonnes * rangs];
        for (Feuille f : feuilles) {
            int hasard = melanger(f.id.hashCode());
            int place = Math.floorMod(hasard, pris.length);
            while (pris[place]) place = (place + 1) % pris.length;
            pris[place] = true;
            float t = taille * (f.requis ? 1F : 0.76F + 0.2F * part(hasard, 4));
            float x = (place % colonnes + 0.5F) * caseL - l / 2 + (caseL - PLACE_LARGEUR * t) * (part(hasard, 8) - 0.5F);
            float y = (place / colonnes + 0.5F) * caseH - h / 2 + (caseH - PLACE_HAUTEUR * t) * (part(hasard, 12) - 0.5F);
            Vec3 centre = new Vec3(milieuX + droite.getStepX() * x, milieuY + y, milieuZ + droite.getStepZ() * x);
            // Le bloc du mur derrière la feuille donne sa lumière.
            liste.add(new Place(f, centre, face, (float) bord - 0.5F, (part(hasard, 16) - 0.5F) * 7F, 0.01F * t,
                lumiere(level, BlockPos.containing(centre), face, bord)));
        }
    }

    private static void parBloc(ClientLevel level, List<BlockPos> blocs, Direction face, List<Place> liste) {
        Direction droite = face.getCounterClockWise();
        int serre = 1;
        while (serre < SERRE && blocs.size() * serre * serre < feuilles.length) serre++;
        int parBloc = serre * serre;
        boolean[] pris = new boolean[blocs.size() * parBloc];
        for (int i = 0; i < Math.min(feuilles.length, pris.length); i++) {
            Feuille f = feuilles[i];
            int hasard = melanger(f.id.hashCode());
            int place = Math.floorMod(hasard, pris.length);
            while (pris[place]) place = (place + 1) % pris.length;
            pris[place] = true;
            BlockPos bloc = blocs.get(place / parBloc);
            float x = (place % parBloc % serre + 0.5F) / serre - 0.5F;
            float y = (place % parBloc / serre + 0.5F) / serre - 0.5F;
            double bord = bord(level, bloc, face);
            Vec3 centre = Vec3.atCenterOf(bloc).add(droite.getStepX() * x, y, droite.getStepZ() * x);
            liste.add(new Place(f, centre, face, (float) bord - 0.5F, (part(hasard, 16) - 0.5F) * 7F, 0.0098F / serre,
                lumiere(level, bloc, face, bord)));
        }
    }

    /** Un nombre de 0 à 1 tiré de quatre bits du hasard : le même pour la même feuille. */
    private static float part(int hasard, int bits) {
        return ((hasard >>> bits) & 15) / 15F;
    }

    private static int melanger(int h) {
        h = (h ^ (h >>> 16)) * 0x45D9F3B;
        h = (h ^ (h >>> 16)) * 0x45D9F3B;
        return h ^ (h >>> 16);
    }

    // --- Dessin : x vers la droite, y vers le bas, z vers le joueur, comme un panneau.

    private interface Trait {
        void tracer(PoseStack pile, Place place);
    }

    private static void couche(List<Place> liste, Vec3 oeil, Trait trait) {
        PoseStack pile = new PoseStack();
        for (Place p : liste) {
            pile.pushPose();
            pile.translate(p.centre().x - oeil.x, p.centre().y - oeil.y, p.centre().z - oeil.z);
            pile.mulPose(Axis.YP.rotationDegrees(-p.face().toYRot()));
            pile.translate(0F, 0F, p.fond() + 0.012F);
            pile.mulPose(Axis.ZP.rotationDegrees(p.angle()));
            pile.scale(p.echelle(), -p.echelle(), 1F);
            // Un fanion remonte de la moitié de sa pointe : il reste centré.
            if (p.feuille().requis) pile.translate(0F, -POINTE / 2, 0F);
            trait.tracer(pile, p);
            pile.popPose();
        }
    }

    private static void ombre(PoseStack pile, Place p, MultiBufferSource encre) {
        pile.translate(3F, 3F, -0.005F);
        papier(pile, p, encre, 0x70000000);
    }

    /** Le parchemin de l'écran de la guilde : bords gardés à leur taille, milieu étiré, pointe pour un fanion. */
    private static void papier(PoseStack pile, Place p, MultiBufferSource encre, int couleur) {
        VertexConsumer v = encre.getBuffer(RenderType.text(PARCHEMIN));
        Matrix4f m = pile.last().pose();
        float[] xs = {-DEMI_LARGEUR, -DEMI_LARGEUR + 6F, 0F, DEMI_LARGEUR - 6F, DEMI_LARGEUR};
        float[] us = {0F, 6F / 64F, 0.5F, 58F / 64F, 1F};
        float[] ys = {-DEMI_HAUTEUR, -DEMI_HAUTEUR + 6F, DEMI_HAUTEUR - 6F, DEMI_HAUTEUR};
        float[] vs = {0F, 6F / 64F, 58F / 64F, 1F};
        float pointe = p.feuille().requis ? POINTE : 0F;
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < 4; i++) {
                coin(v, m, xs[i], ys[j + 1], j + 1 >= 2 ? pointe : 0F, us[i], vs[j + 1], couleur, p);
                coin(v, m, xs[i + 1], ys[j + 1], j + 1 >= 2 ? pointe : 0F, us[i + 1], vs[j + 1], couleur, p);
                coin(v, m, xs[i + 1], ys[j], j >= 2 ? pointe : 0F, us[i + 1], vs[j], couleur, p);
                coin(v, m, xs[i], ys[j], j >= 2 ? pointe : 0F, us[i], vs[j], couleur, p);
            }
        }
    }

    private static void coin(VertexConsumer v, Matrix4f m, float x, float y, float pointe, float u, float w, int couleur, Place p) {
        v.addVertex(m, x, y + pointe * (1F - Math.abs(x) / DEMI_LARGEUR), 0F).setColor(couleur).setUv(u, w).setLight(p.lumiere());
    }

    /** La case ombrée derrière le boss, comme sur les affiches de l'écran. */
    private static void vitrine(PoseStack pile, Place p, MultiBufferSource encre) {
        pile.translate(0F, -4.5F, 0.003F);
        rectangle(pile, 26F, 21.5F, 0x28000000, p, encre);
    }

    private static void image(PoseStack pile, MultiBufferSource encre, Image i, Place p) {
        VertexConsumer v = encre.getBuffer(RenderType.text(i.texture()));
        Matrix4f m = pile.last().pose();
        v.addVertex(m, -i.x(), i.y(), 0F).setColor(-1).setUv(i.u1(), i.v2()).setLight(p.lumiere());
        v.addVertex(m, i.x(), i.y(), 0F).setColor(-1).setUv(i.u2(), i.v2()).setLight(p.lumiere());
        v.addVertex(m, i.x(), -i.y(), 0F).setColor(-1).setUv(i.u2(), i.v1()).setLight(p.lumiere());
        v.addVertex(m, -i.x(), -i.y(), 0F).setColor(-1).setUv(i.u1(), i.v1()).setLight(p.lumiere());
    }

    /** Le boss imprimé, ou son objet aplati tant qu'il n'a pas de photo. */
    private static void objet(PoseStack pile, Place p, MultiBufferSource encre, Minecraft jeu) {
        pile.translate(0F, -4.5F, 0.006F);
        Image image = images.getOrDefault(p.feuille().id, SANS_IMAGE);
        if (image.texture() != null) {
            image(pile, encre, image, p);
            return;
        }
        pile.scale(36F, -36F, 0.004F);
        jeu.getItemRenderer().renderStatic(p.feuille().pile(), ItemDisplayContext.GUI, p.lumiere(), OverlayTexture.NO_OVERLAY,
            pile, encre, jeu.level, 0);
    }

    private static void texte(PoseStack pile, Place p, MultiBufferSource encre, Font police) {
        pile.translate(0F, 0F, 0.004F);
        ecrire(pile, "RECHERCHÉ", -33F, 54F, 1F, ROUGE, p, encre, police);
        ecrire(pile, p.feuille().nom, 21F, 56F, 1F, ENCRE, p, encre, police);
        ecrire(pile, p.feuille().prime + " dinars", 31F, 54F, 0.8F, ENCRE_PALE, p, encre, police);
    }

    private static void tampon(PoseStack pile, Place p, MultiBufferSource encre, Font police) {
        String mot = "prise".equals(p.feuille().etat) ? "EN CHASSE" : "vaincue".equals(p.feuille().etat) ? "À VALIDER" : null;
        if (mot == null) return;
        int couleur = "prise".equals(p.feuille().etat) ? 0xFFB02020 : 0xFFB07400;
        pile.translate(0F, -2F, 0.012F);
        pile.mulPose(Axis.ZP.rotationDegrees(-14F));
        rectangle(pile, 31F, 8F, couleur, p, encre);
        pile.translate(0F, 0F, 0.002F);
        rectangle(pile, 30F, 7F, 0xFFEBDCB9, p, encre);
        pile.translate(0F, 0F, 0.002F);
        ecrire(pile, mot, -4F, 54F, 1.2F, couleur, p, encre, police);
    }

    private static void rectangle(PoseStack pile, float x, float y, int couleur, Place p, MultiBufferSource encre) {
        VertexConsumer v = encre.getBuffer(RenderType.textBackground());
        Matrix4f m = pile.last().pose();
        v.addVertex(m, -x, y, 0F).setColor(couleur).setLight(p.lumiere());
        v.addVertex(m, x, y, 0F).setColor(couleur).setLight(p.lumiere());
        v.addVertex(m, x, -y, 0F).setColor(couleur).setLight(p.lumiere());
        v.addVertex(m, -x, -y, 0F).setColor(couleur).setLight(p.lumiere());
    }

    /** Texte centré, réduit s'il dépasse la largeur. */
    private static void ecrire(PoseStack pile, String texte, float y, float largeur, float voulu, int couleur, Place p,
                               MultiBufferSource encre, Font police) {
        int l = police.width(texte);
        float echelle = Math.min(voulu, largeur / l);
        pile.pushPose();
        pile.translate(0F, y + 4F - 4F * echelle, 0F);
        pile.scale(echelle, echelle, 1F);
        police.drawInBatch(texte, -l / 2F, 0F, couleur, false, pile.last().pose(), encre, Font.DisplayMode.POLYGON_OFFSET, 0, p.lumiere());
        pile.popPose();
    }
}
