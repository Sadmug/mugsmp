package fr.mugsmp.correctif.client;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Les feuilles accrochées sur les blocs de la guilde. guilde.js (serveur)
 * envoie les murs et les affiches de ce joueur ; elles sont dessinées par-dessus
 * les blocs, qui ne changent pas. Les textures viennent du jeu.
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
    /** Au plus 3 x 3 feuilles par bloc, sinon plus rien n'est lisible. */
    private static final int SERRE = 3;

    static final class Feuille {
        String id;
        String nom;
        String icone;
        int prime;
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

    /** Une feuille à sa place : bloc, face, décalage dans la face, et angle. */
    private record Place(Feuille feuille, BlockPos bloc, Direction face, float x, float y, float fond, float angle, float echelle, int lumiere) {
    }

    private static List<Mur> murs = List.of();
    private static Feuille[] feuilles = {};
    private static List<List<Place>> places = List.of();
    private static ClientLevel monde;
    private static long prochain;
    private static boolean panne;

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
                couche(liste, oeil, (pile, p) -> papier(pile, p, encre));
                if (!lisible) continue;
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
        int serre = 1;
        while (serre < SERRE && blocs.size() * serre * serre < feuilles.length) serre++;
        int parBloc = serre * serre;
        boolean[] pris = new boolean[blocs.size() * parBloc];
        for (int i = 0; i < Math.min(feuilles.length, pris.length); i++) {
            Feuille f = feuilles[i];
            // Le hasard vient du nom du boss : une feuille garde sa place.
            int hasard = melanger(f.id.hashCode());
            int place = Math.floorMod(hasard, pris.length);
            while (pris[place]) place = (place + 1) % pris.length;
            pris[place] = true;
            BlockPos bloc = blocs.get(place / parBloc);
            int case_ = place % parBloc;
            float x = ((case_ % serre) + 0.5F) / serre - 0.5F + (((hasard >>> 8) & 15) / 15F - 0.5F) * 0.14F / serre;
            float y = ((case_ / serre) + 0.5F) / serre - 0.5F;
            float angle = (((hasard >>> 16) & 15) / 15F - 0.5F) * 9F;
            BlockState etat = level.getBlockState(bloc);
            VoxelShape forme = etat.getShape(level, bloc);
            Direction.Axis axe = face.getAxis();
            double bord = face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? forme.max(axe) : 1 - forme.min(axe);
            liste.add(new Place(f, bloc, face, x, y, (float) bord - 0.5F, angle, 0.01F / serre,
                LevelRenderer.getLightColor(level, bord < 0.99 ? bloc : bloc.relative(face))));
        }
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
            pile.translate(p.bloc().getX() + 0.5 - oeil.x, p.bloc().getY() + 0.5 - oeil.y, p.bloc().getZ() + 0.5 - oeil.z);
            pile.mulPose(Axis.YP.rotationDegrees(-p.face().toYRot()));
            pile.translate(p.x(), p.y(), p.fond() + 0.008F);
            pile.mulPose(Axis.ZP.rotationDegrees(p.angle()));
            pile.scale(p.echelle(), -p.echelle(), 1F);
            trait.tracer(pile, p);
            pile.popPose();
        }
    }

    private static void papier(PoseStack pile, Place p, MultiBufferSource encre) {
        VertexConsumer v = encre.getBuffer(RenderType.text(PARCHEMIN));
        Matrix4f m = pile.last().pose();
        v.addVertex(m, -DEMI_LARGEUR, DEMI_HAUTEUR, 0F).setColor(-1).setUv(0F, 1F).setLight(p.lumiere());
        v.addVertex(m, DEMI_LARGEUR, DEMI_HAUTEUR, 0F).setColor(-1).setUv(1F, 1F).setLight(p.lumiere());
        v.addVertex(m, DEMI_LARGEUR, -DEMI_HAUTEUR, 0F).setColor(-1).setUv(1F, 0F).setLight(p.lumiere());
        v.addVertex(m, -DEMI_LARGEUR, -DEMI_HAUTEUR, 0F).setColor(-1).setUv(0F, 0F).setLight(p.lumiere());
    }

    /** L'objet du boss, aplati comme une image imprimée. */
    private static void objet(PoseStack pile, Place p, MultiBufferSource encre, Minecraft jeu) {
        pile.translate(0F, -4F, 0.006F);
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
