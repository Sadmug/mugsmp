package fr.mugsmp.correctif.client;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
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
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Les feuilles accrochées sur les blocs de la guilde. guilde.js (serveur)
 * envoie les murs et les affiches de ce joueur ; elles sont dessinées par-dessus
 * les blocs, qui ne changent pas. Les murs voisins ne font qu'un seul panneau, et
 * seul un clic sur la face des feuilles ouvre la guilde. Les textures viennent du jeu. Chaque boss est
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
    private static final float DEMI_LARGEUR = Eparpillage.DEMI_LARGEUR;
    private static final float DEMI_HAUTEUR = Eparpillage.DEMI_HAUTEUR;
    private static final float POINTE = Eparpillage.POINTE;
    /** Taille de la feuille la moins payée et de la mieux payée. */
    private static final float MAL_PAYEE = 0.72F;
    private static final float BIEN_PAYEE = 1.3F;
    /** Des murs plus proches que ça se partagent les feuilles : pas deux fois le même boss. */
    private static final double VOISINS = 16;

    static final class Feuille {
        String id;
        String nom;
        String icone;
        int prime;
        /** Prime sans le bonus de mission : la taille de la feuille ne change pas quand on la prend. */
        int base;
        /** Boss qui ouvre un palier : sa feuille est un fanion. */
        boolean requis;
        /** libre, prise ou vaincue. */
        String etat;
        private transient ItemStack pile;

        ItemStack pile() {
            if (this.pile == null) this.pile = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(this.icone)));
            return this.pile;
        }

        int paie() {
            return this.base > 0 ? this.base : this.prime;
        }
    }

    static final class Donnees {
        String[] murs;
        Feuille[] affiches;
    }

    /** "dimension x1 y1 z1 x2 y2 z2 face" puis les blocs retirés, "x,y,z" chacun. */
    private record Mur(String dimension, BlockPos bas, BlockPos haut, Direction face, Set<BlockPos> trous, AABB boite) {
        static Mur lire(String texte) {
            String[] m = texte.split(" ");
            BlockPos bas = new BlockPos(Integer.parseInt(m[1]), Integer.parseInt(m[2]), Integer.parseInt(m[3]));
            BlockPos haut = new BlockPos(Integer.parseInt(m[4]), Integer.parseInt(m[5]), Integer.parseInt(m[6]));
            Direction face = m.length > 7 ? Direction.byName(m[7]) : null;
            // Le serveur donne vite un côté aux murs d'avant, qui n'en ont pas.
            if (face == null || face.getAxis().isVertical()) face = bas.getX() == haut.getX() && bas.getZ() != haut.getZ() ? Direction.WEST : Direction.NORTH;
            Set<BlockPos> trous = new HashSet<>();
            for (int i = 8; i < m.length; i++) {
                String[] p = m[i].split(",");
                trous.add(new BlockPos(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])));
            }
            return new Mur(m[0], bas, haut, face, trous, AABB.encapsulatingFullBlocks(bas, haut));
        }

        boolean contient(BlockPos p) {
            return p.getX() >= this.bas.getX() && p.getX() <= this.haut.getX() && p.getY() >= this.bas.getY()
                && p.getY() <= this.haut.getY() && p.getZ() >= this.bas.getZ() && p.getZ() <= this.haut.getZ();
        }
    }

    /** Une feuille à sa place : son centre dans le mur, sa face, la distance jusqu'à la surface, son angle. */
    private record Place(Feuille feuille, Vec3 centre, Direction face, float fond, float angle, float echelle, int lumiere) {
    }

    /** Tous les blocs voisins d'un même plan, et les feuilles posées dessus. */
    private record Panneau(AABB boite, List<Place> places) {
    }

    private static List<Mur> murs = List.of();
    private static Feuille[] feuilles = {};
    private static List<Panneau> panneaux = List.of();
    /** Places déjà tirées au sort : elles ne changent que si le panneau change ou si une feuille arrive. */
    private static Map<String, Eparpillage.Tirage> tirages = Map.of();
    private static Consumer<String> envoyer = clic -> { };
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
    public static void recevoir(String json, Consumer<String> clic) {
        Minecraft.getInstance().execute(() -> {
            try {
                Donnees recues = new Gson().fromJson(json, Donnees.class);
                murs = Arrays.stream(recues.murs).map(Mur::lire).toList();
                feuilles = recues.affiches;
                envoyer = clic;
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
        panneaux = List.of();
        tirages = Map.of();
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
        if (panne || panneaux.isEmpty() || jeu.level == null || jeu.level != monde || jeu.player == null) return;
        long temps = System.nanoTime() / 1_000_000L;
        if (temps < prochainePhoto) return;
        for (Panneau panneau : panneaux) {
            if (panneau.boite().distanceToSqr(jeu.player.position()) > LISIBLE * LISIBLE) continue;
            for (Place p : panneau.places()) {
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
            for (Panneau panneau : panneaux) {
                List<Place> liste = panneau.places();
                if (liste.isEmpty() || !event.getFrustum().isVisible(panneau.boite())) continue;
                dessine = true;
                boolean lisible = panneau.boite().distanceToSqr(oeil) < LISIBLE * LISIBLE;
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

    // --- Clic : sur la face des feuilles, entre elles aussi. Le dos et les côtés
    // restent ceux d'un bloc normal.

    @SubscribeEvent
    static void cliquer(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft jeu = Minecraft.getInstance();
        if (!event.isUseItem() || jeu.player == null || jeu.level == null || jeu.player.isSpectator()) return;
        if (jeu.player.isCreative() && jeu.player.isShiftKeyDown()) return;
        if (!(jeu.hitResult instanceof BlockHitResult vise) || vise.getType() != BlockHitResult.Type.BLOCK) return;
        BlockPos bloc = vise.getBlockPos();
        if (!surPanneau(jeu.level, bloc, vise.getDirection())) return;
        event.setSwingHand(true);
        event.setCanceled(true);
        envoyer.accept(bloc.getX() + " " + bloc.getY() + " " + bloc.getZ() + " " + vise.getDirection().getName());
    }

    private static boolean surPanneau(ClientLevel level, BlockPos bloc, Direction face) {
        String dimension = level.dimension().location().toString();
        for (Mur mur : murs) {
            if (mur.face() == face && mur.dimension().equals(dimension) && mur.contient(bloc) && !mur.trous().contains(bloc)) return true;
        }
        return false;
    }

    // --- Où va chaque feuille

    private static void placer(ClientLevel level, Vec3 oeil) {
        String dimension = level.dimension().location().toString();
        List<Mur> reste = new ArrayList<>(murs.stream().filter(mur -> mur.dimension().equals(dimension)).toList());
        List<Panneau> tout = new ArrayList<>();
        Map<String, Eparpillage.Tirage> tires = new HashMap<>();
        while (!reste.isEmpty()) {
            List<Mur> groupe = new ArrayList<>(List.of(reste.removeFirst()));
            for (int i = 0; i < groupe.size(); i++) {
                AABB autour = groupe.get(i).boite().inflate(VOISINS);
                for (Mur autre : List.copyOf(reste)) {
                    if (!autour.intersects(autre.boite())) continue;
                    reste.remove(autre);
                    groupe.add(autre);
                }
            }
            if (groupe.stream().anyMatch(mur -> mur.boite().distanceToSqr(oeil) < LOIN * LOIN)) accrocher(level, groupe, tout, tires);
        }
        panneaux = tout;
        tirages = tires;
    }

    /** Un plan du monde : une face et sa profondeur. */
    private record Plan(Direction face, int profondeur) {
    }

    private static int gauche(Direction droite, BlockPos p) {
        return p.getX() * droite.getStepX() + p.getZ() * droite.getStepZ();
    }

    private static void accrocher(ClientLevel level, List<Mur> groupe, List<Panneau> tout, Map<String, Eparpillage.Tirage> tires) {
        // Les blocs voisins du même plan fusionnent, quel que soit le mur d'où ils viennent.
        Map<Plan, Set<BlockPos>> plans = new LinkedHashMap<>();
        for (Mur mur : groupe) {
            Direction face = mur.face();
            for (BlockPos p : BlockPos.betweenClosed(mur.bas(), mur.haut())) {
                BlockPos devant = p.relative(face);
                if (mur.trous().contains(p) || mur.contient(devant) || level.getBlockState(p).getShape(level, p).isEmpty()) continue;
                if (level.getBlockState(devant).isFaceSturdy(level, devant, face.getOpposite())) continue;
                plans.computeIfAbsent(new Plan(face, face.getAxis() == Direction.Axis.X ? p.getX() : p.getZ()), plan -> new HashSet<>()).add(p.immutable());
            }
        }
        List<Plan> faces = List.copyOf(plans.keySet());
        List<Eparpillage.Surface> surfaces = new ArrayList<>();
        List<BlockPos> coins = new ArrayList<>();
        StringBuilder cle = new StringBuilder();
        for (Plan plan : faces) {
            Direction droite = plan.face().getCounterClockWise();
            Set<BlockPos> blocs = plans.get(plan);
            int u1 = Integer.MAX_VALUE, u2 = Integer.MIN_VALUE, y1 = Integer.MAX_VALUE, y2 = Integer.MIN_VALUE;
            for (BlockPos p : blocs) {
                u1 = Math.min(u1, gauche(droite, p));
                u2 = Math.max(u2, gauche(droite, p));
                y1 = Math.min(y1, p.getY());
                y2 = Math.max(y2, p.getY());
            }
            int large = u2 - u1 + 1;
            boolean[] libre = new boolean[large * (y2 - y1 + 1)];
            for (BlockPos p : blocs) libre[(p.getY() - y1) * large + gauche(droite, p) - u1] = true;
            surfaces.add(new Eparpillage.Surface(large, y2 - y1 + 1, libre));
            boolean enX = plan.face().getAxis() == Direction.Axis.X;
            coins.add(new BlockPos(enX ? plan.profondeur() : u1 * droite.getStepX(), y1, enX ? u1 * droite.getStepZ() : plan.profondeur()));
            cle.append(plan).append(coins.getLast()).append(large).append(Arrays.toString(libre));
        }
        int graine = cle.toString().hashCode();
        int moins = Arrays.stream(feuilles).mapToInt(Feuille::paie).min().orElse(0);
        int plus = Arrays.stream(feuilles).mapToInt(Feuille::paie).max().orElse(0);
        List<Eparpillage.Demande> demandes = new ArrayList<>();
        for (Feuille f : feuilles) {
            float paie = plus == moins ? 0.5F : (float) Math.sqrt((f.paie() - moins) / (double) (plus - moins));
            demandes.add(new Eparpillage.Demande(f.id, MAL_PAYEE + (BIEN_PAYEE - MAL_PAYEE) * paie, f.requis));
        }
        Eparpillage.Tirage tirage = Eparpillage.garder(tirages.get(cle.toString()), demandes);
        if (tirage == null) tirage = new Eparpillage.Tirage(demandes, Eparpillage.placer(surfaces, demandes, graine));
        tires.put(cle.toString(), tirage);

        List<List<Place>> listes = new ArrayList<>();
        for (Plan plan : faces) listes.add(new ArrayList<>());
        for (Eparpillage.Pose pose : tirage.poses()) {
            Plan plan = faces.get(pose.surface());
            listes.get(pose.surface()).add(poser(level, plan, coins.get(pose.surface()), plans.get(plan), feuilles[pose.demande()], pose));
        }
        for (int i = 0; i < listes.size(); i++) {
            List<BlockPos> blocs = List.copyOf(plans.get(faces.get(i)));
            AABB boite = new AABB(blocs.getFirst());
            for (BlockPos p : blocs) boite = boite.minmax(new AABB(p));
            tout.add(new Panneau(boite.inflate(0.5), listes.get(i)));
        }
    }

    private static Place poser(ClientLevel level, Plan plan, BlockPos coin, Set<BlockPos> blocs, Feuille f, Eparpillage.Pose pose) {
        Direction face = plan.face();
        Direction droite = face.getCounterClockWise();
        // Milieu du bloc en bas à gauche, puis le chemin jusqu'au centre de la feuille.
        Vec3 centre = Vec3.atCenterOf(coin).add(droite.getStepX() * (pose.x() - 0.5), pose.y() - 0.5, droite.getStepZ() * (pose.x() - 0.5));
        // Elle peut couvrir plusieurs blocs : elle passe devant le plus épais.
        double bord = 0;
        float[] forme = Eparpillage.forme(pose, f.requis);
        for (BlockPos p : blocs) {
            int x = gauche(droite, p) - gauche(droite, coin);
            int y = p.getY() - coin.getY();
            boolean droiteDe = false, gaucheDe = false, dessus = false, dessous = false;
            for (int i = 0; i < forme.length; i += 2) {
                gaucheDe |= forme[i] < x + 1;
                droiteDe |= forme[i] > x;
                dessous |= forme[i + 1] < y + 1;
                dessus |= forme[i + 1] > y;
            }
            if (gaucheDe && droiteDe && dessous && dessus) bord = Math.max(bord, bord(level, p, face));
        }
        return new Place(f, centre, face, (float) bord - 0.5F, pose.angle(), pose.echelle(), lumiere(level, BlockPos.containing(centre), face, bord));
    }

    private static double bord(ClientLevel level, BlockPos bloc, Direction face) {
        VoxelShape forme = level.getBlockState(bloc).getShape(level, bloc);
        return face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? forme.max(face.getAxis()) : 1 - forme.min(face.getAxis());
    }

    private static int lumiere(ClientLevel level, BlockPos bloc, Direction face, double bord) {
        return LevelRenderer.getLightColor(level, bord < 0.99 ? bloc : bloc.relative(face));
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
        pile.translate(Eparpillage.OMBRE, Eparpillage.OMBRE, -0.005F);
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

    /** Le décor derrière le boss et son liseré, comme sur les affiches de l'écran. */
    private static void vitrine(PoseStack pile, Place p, MultiBufferSource encre) {
        pile.translate(0F, -4.5F, 0.002F);
        rectangle(pile, 27F, 22.5F, ENCRE, p, encre);
        pile.translate(0F, 0F, 0.002F);
        float x = 26F, y = 21.5F;
        float u = x / Fonds.BLOC, w = y / Fonds.BLOC;
        int teinte = FastColor.ARGB32.colorFromFloat(1F, Fonds.TEINTE, Fonds.TEINTE, Fonds.TEINTE);
        VertexConsumer v = encre.getBuffer(RenderType.text(Fonds.de(p.feuille().id)));
        Matrix4f m = pile.last().pose();
        // La texture se répète autour du milieu de la case.
        v.addVertex(m, -x, y, 0F).setColor(teinte).setUv(-u, w).setLight(p.lumiere());
        v.addVertex(m, x, y, 0F).setColor(teinte).setUv(u, w).setLight(p.lumiere());
        v.addVertex(m, x, -y, 0F).setColor(teinte).setUv(u, -w).setLight(p.lumiere());
        v.addVertex(m, -x, -y, 0F).setColor(teinte).setUv(-u, -w).setLight(p.lumiere());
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
        pile.translate(0F, -4.5F, 0.007F);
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
