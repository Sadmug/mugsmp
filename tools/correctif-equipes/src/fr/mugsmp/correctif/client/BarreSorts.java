package fr.mugsmp.correctif.client;

import io.redspace.ironsspellbooks.config.ClientConfigs;
import io.redspace.ironsspellbooks.gui.overlays.SpellBarOverlay;
import io.redspace.ironsspellbooks.player.ClientRenderCache;
import java.util.List;
import net.minecraft.world.phys.Vec2;
import net.spell_engine.client.SpellEngineClient;
import net.spell_engine.client.gui.HudElement;

/** Place les sorts d'Iron's Spells juste au-dessus de la barre des classes, sur le même axe. */
public final class BarreSorts {
    private static final int CASE = 22;
    /** Hauteur de la touche dessinée au-dessus des cases de classe, plus un pixel. */
    private static final int TOUCHE = 12;
    private static final int MARGE = 2;

    private BarreSorts() {}

    /** Coin de la barre des sorts, ou null si le joueur l'a mise ailleurs. */
    public static int[] coin(int largeur, int hauteur) {
        List<Vec2> cases = ClientRenderCache.relativeSpellBarSlotLocations;
        if (cases.isEmpty() || ClientConfigs.SPELL_BAR_ANCHOR.get() != SpellBarOverlay.Anchor.Hotbar) return null;
        HudElement classes = SpellEngineClient.hudConfig.value.hotbar;
        Vec2 centre = classes.origin.getPoint(largeur, hauteur).add(classes.offset);
        int[] coin = place(centre.x, centre.y, largeur, cases);
        coin[0] += ClientConfigs.SPELL_BAR_X_OFFSET.get();
        coin[1] += ClientConfigs.SPELL_BAR_Y_OFFSET.get();
        return coin;
    }

    static int[] place(float centreX, float centreY, int largeur, List<Vec2> cases) {
        int gauche = Integer.MAX_VALUE, droite = Integer.MIN_VALUE, haut = Integer.MAX_VALUE, bas = Integer.MIN_VALUE;
        for (Vec2 c : cases) {
            gauche = Math.min(gauche, (int) c.x);
            droite = Math.max(droite, (int) c.x + CASE);
            haut = Math.min(haut, (int) c.y);
            bas = Math.max(bas, (int) c.y + CASE);
        }
        // Le cadre des classes déborde de deux pixels à droite : son milieu est un pixel plus loin.
        int x = Math.round(centreX + 1 - (gauche + droite) / 2f);
        x = Math.max(MARGE - gauche, Math.min(x, largeur - MARGE - droite));
        int y = Math.round(centreY) - CASE / 2 - TOUCHE - bas;
        // Barre des classes en haut de l'écran : les sorts passent dessous.
        if (y + haut < MARGE) y = Math.round(centreY) + CASE / 2 + MARGE - haut;
        return new int[] {x, y};
    }
}
