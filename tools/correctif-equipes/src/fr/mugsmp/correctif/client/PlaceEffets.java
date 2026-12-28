package fr.mugsmp.correctif.client;

import java.util.List;
import net.minecraft.client.renderer.Rect2i;

/** La place libre à côté d'un menu : le bord d'où partent les effets, et la largeur disponible. */
public record PlaceEffets(int depart, int largeur) {
    /** À gauche du menu et des panneaux qui lui sont collés. */
    public static PlaceEffets gauche(int bord, int haut, int hauteur, int minimum, int marge, List<Rect2i> zones) {
        int depart = bord;
        boolean bouge = true;
        while (bouge) {
            bouge = false;
            for (Rect2i zone : zones) {
                if (genante(zone, haut, hauteur) && zone.getX() < depart && zone.getX() + zone.getWidth() > depart - minimum) {
                    depart = zone.getX();
                    bouge = true;
                }
            }
        }
        int limite = 0;
        for (Rect2i zone : zones) {
            int fin = zone.getX() + zone.getWidth();
            if (genante(zone, haut, hauteur) && fin <= depart) limite = Math.max(limite, fin);
        }
        return new PlaceEffets(depart, depart - limite - marge);
    }

    /** La même chose à droite, en regardant l'écran dans un miroir. */
    public static PlaceEffets droite(int bord, int haut, int hauteur, int minimum, int marge, int ecran, List<Rect2i> zones) {
        List<Rect2i> miroir = zones.stream()
                .map(zone -> new Rect2i(ecran - zone.getX() - zone.getWidth(), zone.getY(), zone.getWidth(), zone.getHeight()))
                .toList();
        PlaceEffets place = gauche(ecran - bord, haut, hauteur, minimum, marge, miroir);
        return new PlaceEffets(ecran - place.depart, place.largeur);
    }

    private static boolean genante(Rect2i zone, int haut, int hauteur) {
        return zone.getWidth() > 0 && zone.getHeight() > 0
                && zone.getY() < haut + hauteur && zone.getY() + zone.getHeight() > haut;
    }
}
