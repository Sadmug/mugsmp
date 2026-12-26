package fr.mugsmp.correctif.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Un boss en 3D dans une case de l'écran. La créature n'existe que pour le
 * dessin : elle n'est jamais ajoutée au monde. Si un mod refuse d'être dessiné
 * ainsi, le portrait se coupe pour ce boss et l'écran montre son objet.
 */
final class Portrait {
    private static final Logger JOURNAL = LoggerFactory.getLogger("MugSMP Correctif");

    /** Taille du dessin pour les boss dont le modèle dépasse leur boîte de collision. */
    private static final Map<String, Float> TAILLES = Map.of(
        "mowziesmobs:frostmaw", 0.6F,
        "minecraft:elder_guardian", 0.6F,
        "cataclysm:the_leviathan", 0.45F,
        "cataclysm:ignis", 0.75F,
        "cataclysm:ender_guardian", 0.85F,
        "cataclysm:scylla", 0.85F,
        "cataclysm:maledictus", 0.85F);

    private final String id;
    private Entity creature;
    private boolean essaye;
    private boolean panne;

    Portrait(String id) {
        this.id = id;
    }

    boolean charge() {
        return this.essaye;
    }

    void charger() {
        this.essaye = true;
        Minecraft jeu = Minecraft.getInstance();
        try {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(this.id)).orElseThrow();
            this.creature = type.create(jeu.level);
            this.creature.setPos(jeu.player.getX(), jeu.player.getY(), jeu.player.getZ());
            this.creature.xo = this.creature.xOld = this.creature.getX();
            this.creature.yo = this.creature.yOld = this.creature.getY();
            this.creature.zo = this.creature.zOld = this.creature.getZ();
            droit();
        } catch (Exception | LinkageError erreur) {
            couper(erreur);
        }
    }

    private void droit() {
        this.creature.setYRot(0);
        this.creature.yRotO = 0;
        this.creature.setXRot(0);
        this.creature.xRotO = 0;
        if (this.creature instanceof LivingEntity vivant) {
            vivant.yBodyRot = vivant.yBodyRotO = 0;
            vivant.yHeadRot = vivant.yHeadRotO = 0;
        }
    }

    private void couper(Throwable erreur) {
        this.panne = true;
        this.creature = null;
        JOURNAL.warn("Portrait de {} indisponible", this.id, erreur);
    }

    /** Dessine le boss debout dans la case. Renvoie faux s'il faut montrer autre chose. */
    boolean dessiner(GuiGraphics g, PlacesGuilde.Zone zone, float angle, int temps, float partiel) {
        if (this.panne || this.creature == null) return false;
        // Une pile à part : une erreur dans le dessin d'un mod ne dérègle pas l'écran.
        PoseStack pile = new PoseStack();
        pile.last().pose().set(g.pose().last().pose());
        pile.last().normal().set(g.pose().last().normal());
        pile.translate(zone.x() + zone.l() / 2F, zone.y() + zone.h() - zone.h() * 0.08F, 250F);
        g.flush();
        g.enableScissor(zone.x(), zone.y(), zone.x() + zone.l(), zone.y() + zone.h());
        try {
            peindre(pile, g.bufferSource(), taille(zone.l(), zone.h()), angle, temps, partiel);
            return true;
        } catch (Exception | LinkageError erreur) {
            couper(erreur);
            return false;
        } finally {
            g.disableScissor();
        }
    }

    private float taille(float l, float h) {
        float largeur = Math.max(this.creature.getBbWidth(), 0.6F) * 1.45F;
        float hauteur = Math.max(this.creature.getBbHeight(), 0.6F) * 1.2F;
        return 0.92F * TAILLES.getOrDefault(this.id, 1F) * Math.min(l / largeur, h / hauteur);
    }

    private void peindre(PoseStack pile, MultiBufferSource.BufferSource encre, float echelle, float angle, int temps, float partiel) {
        Entity e = this.creature;
        e.tickCount = temps;
        pile.scale(echelle, echelle, -echelle);
        pile.mulPose(Axis.ZP.rotationDegrees(180F));
        pile.mulPose(Axis.XP.rotationDegrees(-8F));
        pile.mulPose(Axis.YP.rotationDegrees((e.getType() == EntityType.ENDER_DRAGON ? 0F : 180F) + angle));
        EntityRenderDispatcher peintre = Minecraft.getInstance().getEntityRenderDispatcher();
        Lighting.setupForEntityInInventory();
        peintre.overrideCameraOrientation(new Quaternionf().rotateY((float) Math.PI));
        peintre.setRenderShadow(false);
        try {
            peintre.render(e, 0, 0, 0, 0F, partiel, pile, encre, LightTexture.FULL_BRIGHT);
        } finally {
            encre.endBatch();
            peintre.setRenderShadow(true);
            Lighting.setupFor3DItems();
        }
    }

    /** Une photo du boss et la partie de l'image qu'il occupe. */
    record Photo(NativeImage image, int x, int y, int l, int h) {
    }

    /**
     * Photographie le boss sur fond transparent, pour les feuilles du mur. À
     * appeler entre deux images du jeu. Renvoie null s'il n'est pas photographiable.
     */
    Photo photo(int cote) {
        if (this.panne || this.creature == null) return null;
        RenderTarget cible = new TextureTarget(cote, cote, true, Minecraft.ON_OSX);
        try {
            float echelle = taille(cote, cote);
            Photo photo = null;
            // Un modèle plus grand que prévu sort du cadre : on recule et on recommence.
            for (int essai = 0; essai < 4; essai++) {
                NativeImage image = prendre(cible, cote, echelle);
                photo = cadrer(image);
                if (photo == null) {
                    image.close();
                    return null;
                }
                boolean coupe = photo.x() == 0 || photo.y() == 0 || photo.x() + photo.l() == cote || photo.y() + photo.h() == cote;
                if (!coupe || essai == 3) break;
                image.close();
                echelle *= 0.65F;
            }
            return photo;
        } catch (Exception | LinkageError erreur) {
            couper(erreur);
            return null;
        } finally {
            cible.destroyBuffers();
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        }
    }

    private NativeImage prendre(RenderTarget cible, int cote, float echelle) {
        cible.setClearColor(0F, 0F, 0F, 0F);
        cible.clear(Minecraft.ON_OSX);
        cible.bindWrite(true);
        Matrix4fStack vue = RenderSystem.getModelViewStack();
        RenderSystem.backupProjectionMatrix();
        vue.pushMatrix();
        try {
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0F, cote, cote, 0F, 1000F, 9000F), VertexSorting.ORTHOGRAPHIC_Z);
            vue.identity().translate(0F, 0F, -5000F);
            RenderSystem.applyModelViewMatrix();
            FogRenderer.setupNoFog();
            PoseStack pile = new PoseStack();
            pile.translate(cote / 2F, cote * 0.9F, 0F);
            peindre(pile, Minecraft.getInstance().renderBuffers().bufferSource(), echelle, 25F, 40, 0F);
        } finally {
            vue.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
        }
        NativeImage image = new NativeImage(cote, cote, false);
        RenderSystem.bindTexture(cible.getColorTextureId());
        image.downloadTexture(0, false);
        image.flipY();
        return image;
    }

    private static Photo cadrer(NativeImage image) {
        int x1 = image.getWidth(), y1 = image.getHeight(), x2 = -1, y2 = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getPixelRGBA(x, y) >>> 24 < 26) continue;
                x1 = Math.min(x1, x);
                x2 = Math.max(x2, x);
                y1 = Math.min(y1, y);
                y2 = Math.max(y2, y);
            }
        }
        // Quelques points seulement : le modèle ne s'est pas vraiment dessiné.
        return x2 - x1 < 8 || y2 - y1 < 8 ? null : new Photo(image, x1, y1, x2 - x1 + 1, y2 - y1 + 1);
    }
}
