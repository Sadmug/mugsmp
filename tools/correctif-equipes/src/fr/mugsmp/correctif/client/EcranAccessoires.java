package fr.mugsmp.correctif.client;

import fr.mugsmp.correctif.MenuAccessoires;
import io.wispforest.accessories.Accessories;
import io.wispforest.accessories.client.AccessoriesClient;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * L'inventaire habituel, et les accessoires dans un panneau collé à sa gauche. Le panneau est fait
 * des bords et des cases de l'inventaire lui-même : il suit le pack de textures du joueur.
 */
public final class EcranAccessoires extends EffectRenderingInventoryScreen<MenuAccessoires> {
    private static final ResourceLocation PASTILLES = ResourceLocation.fromNamespaceAndPath("curios", "textures/gui/curios/inventory.png");
    private static final int BORD = 7;
    private static final int COTE = 18;

    private Button apparences;

    public EcranAccessoires(MenuAccessoires menu, Inventory inventaire, Component titre) {
        super(menu, inventaire, titre);
        titleLabelX = 97;
    }

    public static void enregistrer(RegisterMenuScreensEvent event) {
        event.register(MenuAccessoires.TYPE.get(), EcranAccessoires::new);
    }

    @Override
    protected void init() {
        super.init();
        var decalage = Accessories.config().screenOptions.inventoryButtonOffset();
        addRenderableWidget(new Icone(leftPos + decalage.x, topPos + decalage.y + 1, 8, 8,
                Component.translatable("key.inventory"), bouton -> retour(),
                (dessin, icone) -> dessin.blit(
                        Accessories.of("textures/gui/accessories_open_icon" + (icone.isHovered() ? "_hovered" : "") + ".png"),
                        icone.getX(), icone.getY(), 0, 0, 8, 8, 8, 8)));
        apparences = null;
        if (menu.nombre() == 0) return;
        apparences = addRenderableWidget(new Icone(leftPos - 27, topPos - 18, 20, 17,
                Component.translatable("curios.cosmetic"), bouton -> apparences(),
                (dessin, icone) -> dessin.blitSprite(
                        ResourceLocation.fromNamespaceAndPath("curios",
                                (menu.apparences() ? "cosmetic_on" : "cosmetic_off") + (icone.isHovered() ? "_highlighted" : "")),
                        icone.getX(), icone.getY(), 20, 17)));
    }

    private void apparences() {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MenuAccessoires.APPARENCES);
        menu.basculerApparences();
    }

    /** Rouvre l'inventaire normal sans lâcher l'objet tenu. */
    private void retour() {
        LocalPlayer joueur = minecraft.player;
        ItemStack tenu = menu.getCarried();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MenuAccessoires.RETOUR);
        menu.setCarried(ItemStack.EMPTY);
        joueur.containerMenu = joueur.inventoryMenu;
        joueur.inventoryMenu.setCarried(tenu);
        minecraft.setScreen(new InventoryScreen(joueur));
    }

    /** Ce qui dépasse de l'inventaire : JEI n'écrit rien par-dessus, et y cliquer ne jette pas l'objet tenu. */
    public List<Rect2i> debords() {
        List<Rect2i> zones = new ArrayList<>();
        if (menu.nombre() > 0) zones.add(new Rect2i(leftPos - menu.largeur(), topPos, menu.largeur(), menu.hauteur()));
        if (apparences != null) zones.add(new Rect2i(apparences.getX(), apparences.getY(), apparences.getWidth(), apparences.getHeight()));
        return zones;
    }

    /** La case dont la pastille est sous la souris. */
    private MenuAccessoires.Case pastille(double x, double y) {
        if (menu.apparences() || !menu.getCarried().isEmpty()) return null;
        for (Slot place : menu.slots) {
            if (place instanceof MenuAccessoires.Case choisie && choisie.isActive()) {
                double dx = x - leftPos - place.x - 13;
                double dy = y - topPos - place.y;
                if (dx >= 0 && dx < 6 && dy >= 0 && dy < 6) return choisie;
            }
        }
        return null;
    }

    @Override
    public void render(GuiGraphics dessin, int x, int y, float partiel) {
        super.render(dessin, x, y, partiel);
        renderTooltip(dessin, x, y);
    }

    @Override
    protected void renderTooltip(GuiGraphics dessin, int x, int y) {
        if (pastille(x, y) != null) {
            dessin.renderTooltip(font, Component.translatable("gui.curios.toggle"), x, y);
        } else if (hoveredSlot instanceof MenuAccessoires.Case vide && !vide.hasItem() && menu.getCarried().isEmpty()) {
            dessin.renderComponentTooltip(font, vide.getTooltipData(), x, y);
        } else {
            super.renderTooltip(dessin, x, y);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics dessin, int x, int y) {
        dessin.drawString(font, title, titleLabelX, titleLabelY, 4210752, false);
    }

    @Override
    protected void renderBg(GuiGraphics dessin, float partiel, int x, int y) {
        dessin.blit(INVENTORY_LOCATION, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.nombre() > 0) panneau(dessin, leftPos - menu.largeur(), topPos);
        InventoryScreen.renderEntityInInventoryFollowsMouse(dessin, leftPos + 26, topPos + 8, leftPos + 75, topPos + 78,
                30, 0.0625F, x, y, minecraft.player);
    }

    private void panneau(GuiGraphics dessin, int gauche, int haut) {
        int colonnes = menu.colonnes();
        int largeur = COTE * colonnes;
        int droite = gauche + BORD + largeur;
        dessin.blit(INVENTORY_LOCATION, gauche, haut, 0, 0, BORD + largeur, BORD);
        dessin.blit(INVENTORY_LOCATION, droite, haut, 169, 0, BORD, BORD);
        for (int ligne = 0; ligne < menu.lignes(); ligne++) {
            int y = haut + BORD + COTE * ligne;
            dessin.blit(INVENTORY_LOCATION, gauche, y, 0, 83, BORD, COTE);
            for (int colonne = 0; colonne < colonnes; colonne++) {
                boolean remplie = ligne * colonnes + colonne < menu.nombre();
                dessin.blit(INVENTORY_LOCATION, gauche + BORD + COTE * colonne, y, remplie ? 7 : 100, remplie ? 83 : 60, COTE, COTE);
            }
            dessin.blit(INVENTORY_LOCATION, droite, y, 169, 83, BORD, COTE);
        }
        int bas = haut + BORD + COTE * menu.lignes();
        dessin.blit(INVENTORY_LOCATION, gauche, bas, 0, 159, BORD + largeur, BORD);
        dessin.blit(INVENTORY_LOCATION, droite, bas, 169, 159, BORD, BORD);
    }

    @Override
    protected void renderSlot(GuiGraphics dessin, Slot place) {
        super.renderSlot(dessin, place);
        if (place instanceof MenuAccessoires.Case choisie && !choisie.isCosmetic) {
            dessin.pose().pushPose();
            dessin.pose().translate(0, 0, 205);
            dessin.blit(PASTILLES, place.x + 12, place.y - 1, choisie.montre() ? 75 : 83, 0, 8, 8);
            dessin.pose().popPose();
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int bouton) {
        MenuAccessoires.Case choisie = bouton == 0 ? pastille(x, y) : null;
        if (choisie == null) return super.mouseClicked(x, y, bouton);
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, choisie.index);
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }

    @Override
    protected boolean hasClickedOutside(double x, double y, int gauche, int haut, int bouton) {
        return super.hasClickedOutside(x, y, gauche, haut, bouton)
                && debords().stream().noneMatch(zone -> zone.contains((int) x, (int) y));
    }

    @Override
    public boolean keyPressed(int touche, int code, int modificateurs) {
        if (AccessoriesClient.OPEN_SCREEN.matches(touche, code)) {
            onClose();
            return true;
        }
        return super.keyPressed(touche, code, modificateurs);
    }

    private static final class Icone extends Button {
        private final BiConsumer<GuiGraphics, Icone> image;

        private Icone(int x, int y, int largeur, int hauteur, Component nom, OnPress action, BiConsumer<GuiGraphics, Icone> image) {
            super(x, y, largeur, hauteur, nom, action, DEFAULT_NARRATION);
            this.image = image;
            setTooltip(Tooltip.create(nom));
        }

        @Override
        protected void renderWidget(GuiGraphics dessin, int x, int y, float partiel) {
            image.accept(dessin, this);
        }
    }
}
