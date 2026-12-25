package fr.mugsmp.correctif.client;

/** Calcule où va chaque élément de l'écran de guilde, selon la taille de la fenêtre. */
public final class PlacesGuilde {
    public static final int MARGE = 8;
    public static final int HAUT = 42;
    private static final int ECART = 5;

    public record Zone(int x, int y, int l, int h) {
        public boolean contient(double px, double py) {
            return px >= x && py >= y && px < x + l && py < y + h;
        }
    }

    private PlacesGuilde() {
    }

    public static Zone cadre(int largeur, int hauteur) {
        int l = Math.min(largeur - 12, 430);
        int h = Math.min(hauteur - 12, 250);
        return new Zone((largeur - l) / 2, (hauteur - h) / 2, l, h);
    }

    /** L'intérieur, sous le titre et les onglets. */
    public static Zone interieur(Zone cadre) {
        return new Zone(cadre.x + MARGE, cadre.y + HAUT, cadre.l - 2 * MARGE, cadre.h - HAUT - MARGE);
    }

    public static Zone onglet(Zone cadre, int rang) {
        int l = (cadre.l - 2 * MARGE - 3 * 4) / 4;
        return new Zone(cadre.x + MARGE + rang * (l + 4), cadre.y + 21, l, 17);
    }

    /** Une ou deux rangées centrées. */
    public static Zone[] affiches(Zone cadre, int nombre) {
        Zone z = interieur(cadre);
        int rangees = nombre > 4 ? 2 : 1;
        int colonnes = Math.max(1, (nombre + rangees - 1) / rangees);
        int l = Math.min(100, (z.l - (colonnes - 1) * ECART) / colonnes);
        int h = Math.min(130, (z.h - (rangees - 1) * ECART) / rangees);
        int debutY = z.y + (z.h - rangees * h - (rangees - 1) * ECART) / 2;
        Zone[] places = new Zone[nombre];
        for (int i = 0; i < nombre; i++) {
            int rangee = i / colonnes;
            int dans = Math.min(colonnes, nombre - rangee * colonnes);
            int debutX = z.x + (z.l - dans * l - (dans - 1) * ECART) / 2;
            places[i] = new Zone(debutX + i % colonnes * (l + ECART), debutY + rangee * (h + ECART), l, h);
        }
        return places;
    }

    public static Zone portrait(Zone cadre) {
        Zone z = interieur(cadre);
        return new Zone(z.x, z.y, z.l * 2 / 5, z.h);
    }

    public static Zone fiche(Zone cadre) {
        Zone z = interieur(cadre);
        int gauche = z.l * 2 / 5 + ECART;
        return new Zone(z.x + gauche, z.y, z.l - gauche, z.h);
    }
}
