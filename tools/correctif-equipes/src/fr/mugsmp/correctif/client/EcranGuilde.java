package fr.mugsmp.correctif.client;

import com.google.gson.Gson;
import fr.mugsmp.correctif.client.PlacesGuilde.Zone;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * L'écran de la guilde. guilde.js (serveur) envoie les affiches, cet écran les
 * montre et renvoie seulement l'affiche cliquée : toutes les règles restent au
 * serveur. Les textures viennent du jeu.
 */
public final class EcranGuilde extends Screen {
    private static final ResourceLocation PARCHEMIN = ResourceLocation.withDefaultNamespace("textures/map/map_background.png");
    private static final ResourceLocation PLANCHES = ResourceLocation.withDefaultNamespace("textures/block/dark_oak_planks.png");
    private static final ResourceLocation POUTRE = ResourceLocation.withDefaultNamespace("textures/block/stripped_dark_oak_log.png");
    private static final int ENCRE = 0xFF3B2712;
    private static final int ENCRE_PALE = 0xFF7A5C38;
    private static final int ROUGE = 0xFF9C1C1C;
    private static final int VERT = 0xFF2B6B1F;
    private static final int BLEU = 0xFF1F4E79;

    /** Ce que le serveur envoie. Une affiche scellée n'a que son palier et son état. */
    static final class Affiche {
        String id;
        String nom;
        int palier;
        String rang;
        boolean requis;
        String lieu;
        String conseil;
        int prime;
        String icone;
        /** scellee, libre, prise, vaincue ou validee. */
        String etat;
        String[] chasseurs;

        boolean scellee() {
            return "scellee".equals(this.etat);
        }
    }

    static final class Donnees {
        int palier;
        int remplies;
        int total;
        Affiche[] affiches;
    }

    private final Consumer<String> envoyer;
    private final Map<String, Portrait> portraits = new HashMap<>();
    private Donnees donnees;
    private int onglet;
    private String choisie;
    private int temps;
    private boolean attente;

    private EcranGuilde(Donnees donnees, Consumer<String> envoyer) {
        super(Component.literal("Guilde MugSMP"));
        this.donnees = donnees;
        this.envoyer = envoyer;
        this.onglet = Math.max(1, Math.min(4, donnees.palier));
        for (Affiche a : donnees.affiches) {
            if ("vaincue".equals(a.etat)) {
                this.onglet = a.palier;
                break;
            }
        }
    }

    /** Appelé par le script client : ouvre l'écran, ou met à jour celui qui est ouvert. */
    public static void recevoir(String json, boolean ouvrir, Consumer<String> envoyer) {
        Minecraft jeu = Minecraft.getInstance();
        jeu.execute(() -> {
            Donnees recues = new Gson().fromJson(json, Donnees.class);
            if (jeu.screen instanceof EcranGuilde ecran) {
                ecran.donnees = recues;
                ecran.attente = false;
                ecran.rebuildWidgets();
            } else if (ouvrir && jeu.level != null) {
                jeu.setScreen(new EcranGuilde(recues, envoyer));
            }
        });
    }

    private Zone cadre() {
        return PlacesGuilde.cadre(this.width, this.height);
    }

    private List<Affiche> affichesDuPalier() {
        List<Affiche> liste = new ArrayList<>();
        for (Affiche a : this.donnees.affiches) if (a.palier == this.onglet) liste.add(a);
        return liste;
    }

    private Affiche affiche() {
        for (Affiche a : this.donnees.affiches) if (this.choisie != null && this.choisie.equals(a.id)) return a;
        return null;
    }

    @Override
    protected void init() {
        Zone cadre = cadre();
        Affiche a = affiche();
        if (a == null) {
            String[] rangs = {"B", "A", "S", "SS"};
            for (int i = 0; i < 4; i++) {
                int palier = i + 1;
                Zone z = PlacesGuilde.onglet(cadre, i);
                Button bouton = Button.builder(Component.literal(z.l() < 98 ? "Rang " + rangs[i] : "Palier " + palier + " - Rang " + rangs[i]), b -> {
                    this.onglet = palier;
                    page();
                    rebuildWidgets();
                }).bounds(z.x(), z.y(), z.l(), z.h()).build();
                bouton.active = this.onglet != palier;
                addRenderableWidget(bouton);
            }
            return;
        }
        Zone retour = PlacesGuilde.onglet(cadre, 0);
        addRenderableWidget(Button.builder(Component.literal("< Affiches"), b -> revenir())
            .bounds(retour.x(), retour.y(), retour.l(), retour.h()).build());
        Zone f = PlacesGuilde.fiche(cadre);
        String texte = switch (a.etat) {
            case "libre" -> "Accepter la mission";
            case "prise" -> "Rendre l'affiche";
            case "vaincue" -> "Valider et toucher la prime";
            default -> "Demande remplie";
        };
        Button action = Button.builder(Component.literal(texte), b -> {
            this.attente = true;
            b.active = false;
            this.envoyer.accept(a.id);
        }).bounds(f.x() + 12, f.y() + f.h() - 30, f.l() - 24, 20).build();
        action.active = !this.attente && !"validee".equals(a.etat);
        addRenderableWidget(action);
    }

    private void page() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1F));
    }

    private void revenir() {
        this.choisie = null;
        page();
        rebuildWidgets();
    }

    @Override
    public void tick() {
        this.temps++;
        // Un seul modèle chargé par tick : l'ouverture ne saccade pas.
        for (Affiche a : affichesDuPalier()) {
            if (a.scellee()) continue;
            Portrait p = this.portraits.computeIfAbsent(a.id, Portrait::new);
            if (!p.charge()) {
                p.charger();
                return;
            }
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int bouton) {
        if (super.mouseClicked(x, y, bouton)) return true;
        if (bouton != 0 || affiche() != null) return false;
        List<Affiche> liste = affichesDuPalier();
        Zone[] places = PlacesGuilde.affiches(cadre(), liste.size());
        for (int i = 0; i < places.length; i++) {
            if (places[i].contient(x, y) && !liste.get(i).scellee()) {
                this.choisie = liste.get(i).id;
                page();
                rebuildWidgets();
                return true;
            }
        }
        return false;
    }

    @Override
    public void onClose() {
        if (affiche() != null) revenir();
        else super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int sx, int sy, float partiel) {
        g.fillGradient(0, 0, this.width, this.height, 0xB0100A06, 0xD0100A06);
        Zone c = cadre();
        carreler(g, POUTRE, c.x() - 4, c.y() - 4, c.l() + 8, c.h() + 8);
        g.renderOutline(c.x() - 4, c.y() - 4, c.l() + 8, c.h() + 8, 0xFF1A0F07);
        carreler(g, PLANCHES, c.x(), c.y(), c.l(), c.h());
        g.renderOutline(c.x(), c.y(), c.l(), c.h(), 0xFF1A0F07);
        g.fillGradient(c.x() + 1, c.y() + 1, c.x() + c.l() - 1, c.y() + 14, 0x90000000, 0x00000000);
        g.drawString(this.font, "Guilde MugSMP", c.x() + PlacesGuilde.MARGE, c.y() + 7, 0xFFFFD37A);
        String compte = this.donnees.remplies + " / " + this.donnees.total + " demandes remplies";
        g.drawString(this.font, compte, c.x() + c.l() - PlacesGuilde.MARGE - this.font.width(compte), c.y() + 7, 0xFFE8D9BC);
    }

    @Override
    public void render(GuiGraphics g, int sx, int sy, float partiel) {
        renderBackground(g, sx, sy, partiel);
        Affiche a = affiche();
        if (a != null) detail(g, a, partiel);
        else liste(g, sx, sy, partiel);
        for (var enfant : children()) if (enfant instanceof Renderable element) element.render(g, sx, sy, partiel);
    }

    private void liste(GuiGraphics g, int sx, int sy, float partiel) {
        List<Affiche> liste = affichesDuPalier();
        Zone[] places = PlacesGuilde.affiches(cadre(), liste.size());
        for (int i = 0; i < places.length; i++) petite(g, liste.get(i), places[i], places[i].contient(sx, sy), partiel);
    }

    private void petite(GuiGraphics g, Affiche a, Zone z, boolean visee, float partiel) {
        int milieu = z.x() + z.l() / 2;
        g.fill(z.x() + 3, z.y() + 3, z.x() + z.l() + 2, z.y() + z.h() + 2, 0x70000000);
        if (a.scellee()) {
            g.setColor(0.5F, 0.46F, 0.42F, 1F);
            parchemin(g, z);
            g.setColor(1F, 1F, 1F, 1F);
            centrer(g, "Affiche scellée", milieu, z.y() + z.h() / 2 - 10, z.l() - 12, 1F, ENCRE);
            centrer(g, "Palier " + a.palier, milieu, z.y() + z.h() / 2 + 2, z.l() - 12, 1F, ENCRE);
            return;
        }
        parchemin(g, z);
        if (visee) g.fill(z.x() + 3, z.y() + 3, z.x() + z.l() - 3, z.y() + z.h() - 3, 0x30FFFFFF);
        centrer(g, "RECHERCHÉ", milieu, z.y() + 7, z.l() - 14, 1F, ROUGE);
        Zone cadre = new Zone(z.x() + 7, z.y() + 17, z.l() - 14, z.h() - 43);
        decor(g, a, cadre);
        boss(g, a, cadre, visee ? this.temps * 3 + partiel * 3 + 25 : 25, partiel);
        centrer(g, a.nom, milieu, z.y() + z.h() - 23, z.l() - 12, 1F, ENCRE);
        centrer(g, a.prime + " dinars", milieu, z.y() + z.h() - 13, z.l() - 14, 0.8F, ENCRE_PALE);
        tampon(g, a, milieu, z.y() + 17 + cadre.h() / 2, z.l() - 14);
    }

    private void boss(GuiGraphics g, Affiche a, Zone zone, float angle, float partiel) {
        Portrait p = this.portraits.get(a.id);
        if (p == null || !p.charge() || p.dessiner(g, zone, angle, this.temps, partiel)) return;
        ItemStack pile = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(a.icone)));
        g.pose().pushPose();
        g.pose().translate(zone.x() + zone.l() / 2F, zone.y() + zone.h() / 2F, 0);
        g.pose().scale(2F, 2F, 1F);
        g.renderItem(pile, -8, -8);
        g.pose().popPose();
    }

    private void tampon(GuiGraphics g, Affiche a, int x, int y, int largeur) {
        String texte = switch (a.etat) {
            case "prise" -> "EN CHASSE";
            case "vaincue" -> "À VALIDER";
            case "validee" -> "REMPLIE";
            default -> null;
        };
        if (texte == null) return;
        int couleur = "prise".equals(a.etat) ? 0xFFB02020 : "vaincue".equals(a.etat) ? 0xFFB07400 : VERT;
        int l = this.font.width(texte);
        float echelle = Math.min(1.6F, (largeur - 4) / (l + 8F));
        g.pose().pushPose();
        g.pose().translate(x, y, 600);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-14F));
        g.pose().scale(echelle, echelle, 1F);
        g.fill(-l / 2 - 4, -7, l - l / 2 + 4, 6, 0xE0EBDCB9);
        g.renderOutline(-l / 2 - 4, -7, l + 8, 13, couleur);
        g.drawString(this.font, texte, -l / 2, -4, couleur, false);
        g.pose().popPose();
    }

    private void detail(GuiGraphics g, Affiche a, float partiel) {
        Zone cadre = cadre();
        Zone p = PlacesGuilde.portrait(cadre);
        parchemin(g, p);
        Zone vue = new Zone(p.x() + 9, p.y() + 9, p.l() - 18, p.h() - 18);
        decor(g, a, vue);
        g.fillGradient(vue.x(), vue.y(), vue.x() + vue.l(), vue.y() + vue.h(), 0x00201008, 0x70201008);
        boss(g, a, vue, (this.temps + partiel) * 1.5F + 25F, partiel);
        tampon(g, a, p.x() + p.l() / 2, p.y() + p.h() - 26, p.l() - 24);

        Zone f = PlacesGuilde.fiche(cadre);
        parchemin(g, f);
        int x = f.x() + 12;
        int l = f.l() - 24;
        int y = f.y() + 11;
        centrer(g, a.nom, f.x() + f.l() / 2, y, l, 1.4F, ROUGE);
        y += 14;
        centrer(g, "Rang " + a.rang + (a.requis ? " - ouvre le palier " + (a.palier + 1) : ""), f.x() + f.l() / 2, y, l, 1F, ENCRE_PALE);
        y += 13;
        int bas = f.y() + f.h() - 34;
        int fin = bas - 12 - (a.chasseurs.length > 0 ? 10 : 0);
        y = paragraphe(g, a.lieu, x, y, l, fin, ENCRE) + 4;
        paragraphe(g, a.conseil, x, y, l, fin, BLEU);
        if (a.chasseurs.length > 0) {
            centrer(g, "En chasse : " + String.join(", ", a.chasseurs), f.x() + f.l() / 2, bas - 20, l, 1F, ENCRE_PALE);
        }
        centrer(g, "Prime : " + a.prime + " dinars", f.x() + f.l() / 2, bas - 9, l, 1F, VERT);
    }

    private int paragraphe(GuiGraphics g, String texte, int x, int y, int l, int fin, int couleur) {
        for (FormattedCharSequence ligne : this.font.split(Component.literal(texte), l)) {
            if (y + 9 > fin) break;
            g.drawString(this.font, ligne, x, y, couleur, false);
            y += 10;
        }
        return y;
    }

    /** Texte centré, réduit s'il dépasse la largeur. */
    private void centrer(GuiGraphics g, String texte, int x, int y, int largeur, float voulu, int couleur) {
        int l = this.font.width(texte);
        float echelle = Math.min(voulu, largeur / (float) l);
        g.pose().pushPose();
        g.pose().translate(x, y + 4 - 4 * echelle, 0);
        g.pose().scale(echelle, echelle, 1F);
        g.drawString(this.font, texte, -l / 2, 0, couleur, false);
        g.pose().popPose();
    }

    /** Le décor derrière le boss et son liseré, comme sur les feuilles du mur. */
    private static void decor(GuiGraphics g, Affiche a, Zone z) {
        g.fill(z.x() - 1, z.y() - 1, z.x() + z.l() + 1, z.y() + z.h() + 1, ENCRE);
        g.setColor(Fonds.TEINTE, Fonds.TEINTE, Fonds.TEINTE, 1F);
        g.blit(Fonds.de(a.id), z.x(), z.y(), 0F, 0F, z.l(), z.h(), Fonds.BLOC, Fonds.BLOC);
        g.setColor(1F, 1F, 1F, 1F);
    }

    private static void carreler(GuiGraphics g, ResourceLocation image, int x, int y, int l, int h) {
        g.setColor(0.8F, 0.8F, 0.8F, 1F);
        g.blit(image, x, y, 0F, 0F, l, h, 16, 16);
        g.setColor(1F, 1F, 1F, 1F);
    }

    /** Le parchemin des cartes : bords gardés à leur taille, milieu étiré. */
    private static void parchemin(GuiGraphics g, Zone z) {
        int b = 6;
        int[] dx = {z.x(), z.x() + b, z.x() + z.l() - b};
        int[] dy = {z.y(), z.y() + b, z.y() + z.h() - b};
        int[] dl = {b, z.l() - 2 * b, b};
        int[] dh = {b, z.h() - 2 * b, b};
        int[] u = {0, b, 64 - b};
        int[] ul = {b, 64 - 2 * b, b};
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) g.blit(PARCHEMIN, dx[i], dy[j], dl[i], dh[j], u[i], u[j], ul[i], ul[j], 64, 64);
        }
    }
}
