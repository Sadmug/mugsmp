package fr.mugsmp.correctif.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
        Entity e = this.creature;
        e.tickCount = temps;
        float largeur = Math.max(e.getBbWidth(), 0.6F) * 1.45F;
        float hauteur = Math.max(e.getBbHeight(), 0.6F) * 1.2F;
        float echelle = 0.92F * TAILLES.getOrDefault(this.id, 1F) * Math.min(zone.l() / largeur, zone.h() / hauteur);
        // Une pile à part : une erreur dans le dessin d'un mod ne dérègle pas l'écran.
        PoseStack pile = new PoseStack();
        pile.last().pose().set(g.pose().last().pose());
        pile.last().normal().set(g.pose().last().normal());
        pile.translate(zone.x() + zone.l() / 2F, zone.y() + zone.h() - zone.h() * 0.08F, 250F);
        pile.scale(echelle, echelle, -echelle);
        pile.mulPose(Axis.ZP.rotationDegrees(180F));
        pile.mulPose(Axis.XP.rotationDegrees(-8F));
        pile.mulPose(Axis.YP.rotationDegrees((e.getType() == EntityType.ENDER_DRAGON ? 0F : 180F) + angle));
        EntityRenderDispatcher peintre = Minecraft.getInstance().getEntityRenderDispatcher();
        g.flush();
        g.enableScissor(zone.x(), zone.y(), zone.x() + zone.l(), zone.y() + zone.h());
        Lighting.setupForEntityInInventory();
        peintre.overrideCameraOrientation(new Quaternionf().rotateY((float) Math.PI));
        peintre.setRenderShadow(false);
        try {
            peintre.render(e, 0, 0, 0, 0F, partiel, pile, g.bufferSource(), LightTexture.FULL_BRIGHT);
            g.flush();
            return true;
        } catch (Exception | LinkageError erreur) {
            couper(erreur);
            return false;
        } finally {
            peintre.setRenderShadow(true);
            Lighting.setupFor3DItems();
            g.disableScissor();
        }
    }
}
