package fr.mugsmp.correctif.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * Où va chaque feuille de la guilde : au hasard sur les murs, sans jamais en
 * toucher une autre ni dépasser. Que du calcul, sans rien du jeu : les mêmes murs
 * et les mêmes feuilles donnent toujours le même résultat.
 */
final class Eparpillage {
    static final float DEMI_LARGEUR = 33F;
    static final float DEMI_HAUTEUR = 43F;
    /** Longueur de la pointe d'un fanion. */
    static final float POINTE = 14F;
    /** Décalage de l'ombre, vers la droite et vers le bas. */
    static final float OMBRE = 3F;

    private static final float VIDE = 1.5F;
    private static final float PENCHE = 5F;
    private static final float GRAND = 1.35F;
    private static final float PETIT = 0.26F;
    private static final int ESSAIS = 300;

    private Eparpillage() {
    }

    /** Un mur vu de face : "libre" dit quels blocs portent des feuilles, ligne par ligne depuis le bas à gauche. */
    record Surface(int large, int haut, boolean[] libre) {
    }

    record Demande(String id, float taille, boolean fanion) {
    }

    /** x et y en blocs depuis le coin en bas à gauche du mur ; echelle en blocs par unité. */
    record Pose(int demande, int surface, float x, float y, float angle, float echelle) {
    }

    /** Un tirage déjà affiché, à garder tant que le mur ne change pas. */
    record Tirage(List<Demande> demandes, List<Pose> poses) {
    }

    /**
     * Le même tirage pour la nouvelle liste : chaque feuille reste où elle est, celles
     * qui ne sont plus demandées partent. Renvoie null s'il faut retirer au sort : une
     * nouvelle feuille arrive, ou une place se libère alors que tout ne tenait pas.
     */
    static Tirage garder(Tirage ancien, List<Demande> demandes) {
        if (ancien == null) return null;
        if (ancien.demandes().equals(demandes)) return ancien;
        if (ancien.poses().size() < ancien.demandes().size() && demandes.size() != ancien.demandes().size()) return null;
        Map<String, Integer> rangs = new HashMap<>();
        for (int i = 0; i < demandes.size(); i++) rangs.put(demandes.get(i).id(), i);
        int connues = 0;
        for (Demande d : ancien.demandes()) if (rangs.containsKey(d.id())) connues++;
        if (connues != demandes.size()) return null;
        List<Pose> poses = new ArrayList<>();
        for (Pose p : ancien.poses()) {
            Integer rang = rangs.get(ancien.demandes().get(p.demande()).id());
            if (rang != null) poses.add(new Pose(rang, p.surface(), p.x(), p.y(), p.angle(), p.echelle()));
        }
        return new Tirage(demandes, poses);
    }

    static List<Pose> placer(List<Surface> murs, List<Demande> demandes, int graine) {
        List<int[]> blocs = new ArrayList<>();
        for (int s = 0; s < murs.size(); s++) {
            for (int i = 0; i < murs.get(s).libre().length; i++) {
                if (murs.get(s).libre()[i]) blocs.add(new int[] {s, i % murs.get(s).large(), i / murs.get(s).large()});
            }
        }
        if (blocs.isEmpty() || demandes.isEmpty()) return List.of();
        List<Integer> ordre = new ArrayList<>();
        for (int i = 0; i < demandes.size(); i++) ordre.add(i);
        // Les grandes d'abord : les petites se glissent entre elles.
        List<Integer> grandes = new ArrayList<>(ordre);
        grandes.sort(Comparator.comparingDouble(i -> -demandes.get(i).taille()));
        for (float t = GRAND; t > PETIT; t *= 0.94F) {
            List<Pose> poses = essayer(murs, blocs, demandes, grandes, t, graine);
            if (poses.size() == demandes.size()) return poses;
        }
        // Tout ne tient pas : les premières de la liste passent avant.
        return essayer(murs, blocs, demandes, ordre, PETIT, graine);
    }

    private static List<Pose> essayer(List<Surface> murs, List<int[]> blocs, List<Demande> demandes, List<Integer> ordre, float t, int graine) {
        List<Pose> poses = new ArrayList<>();
        List<float[]> formes = new ArrayList<>();
        for (int i : ordre) {
            Demande d = demandes.get(i);
            SplittableRandom hasard = new SplittableRandom(d.id().hashCode() * 31L + graine);
            float angle = (float) (hasard.nextDouble() * 2 - 1) * PENCHE;
            for (int essai = 0; essai < ESSAIS; essai++) {
                int[] bloc = blocs.get(hasard.nextInt(blocs.size()));
                Pose p = new Pose(i, bloc[0], bloc[1] + (float) hasard.nextDouble(), bloc[2] + (float) hasard.nextDouble(), angle, 0.01F * t * d.taille());
                float[] forme = forme(p, d.fanion());
                if (!tient(murs.get(p.surface()), forme)) continue;
                boolean libre = true;
                for (int j = 0; j < poses.size() && libre; j++) {
                    libre = poses.get(j).surface() != p.surface() || !touche(forme, formes.get(j));
                }
                if (!libre) continue;
                poses.add(p);
                formes.add(forme);
                break;
            }
        }
        // Une feuille impossible à placer ne doit pas bloquer les suivantes : l'appelant compte.
        return poses;
    }

    /** Contour de la feuille avec son ombre et un peu de vide, en blocs : x, y, x, y... */
    static float[] forme(Pose p, boolean fanion) {
        float pointe = fanion ? POINTE : 0F;
        float g = -DEMI_LARGEUR - VIDE;
        float d = DEMI_LARGEUR + OMBRE + VIDE;
        float h = -DEMI_HAUTEUR - VIDE;
        float b = DEMI_HAUTEUR + OMBRE + VIDE;
        float[] f = {g, h, d, h, d, b, OMBRE, b + pointe, 0F, b + pointe, g, b};
        double angle = Math.toRadians(p.angle());
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        for (int i = 0; i < f.length; i += 2) {
            float x = f[i] * p.echelle();
            float y = -(f[i + 1] - pointe / 2) * p.echelle();
            f[i] = p.x() + x * cos - y * sin;
            f[i + 1] = p.y() + x * sin + y * cos;
        }
        return f;
    }

    /** Vrai si tous les blocs derrière la feuille en portent. */
    static boolean tient(Surface mur, float[] f) {
        float x1 = f[0], x2 = f[0], y1 = f[1], y2 = f[1];
        for (int i = 2; i < f.length; i += 2) {
            x1 = Math.min(x1, f[i]);
            x2 = Math.max(x2, f[i]);
            y1 = Math.min(y1, f[i + 1]);
            y2 = Math.max(y2, f[i + 1]);
        }
        if (x1 < 0 || y1 < 0 || x2 >= mur.large() || y2 >= mur.haut()) return false;
        for (int y = (int) y1; y <= (int) y2; y++) {
            for (int x = (int) x1; x <= (int) x2; x++) {
                if (!mur.libre()[y * mur.large() + x]) return false;
            }
        }
        return true;
    }

    /** Deux contours se touchent, sauf si une ligne passe entre eux. */
    static boolean touche(float[] a, float[] b) {
        return !separe(a, a, b) && !separe(b, a, b);
    }

    private static boolean separe(float[] bords, float[] a, float[] b) {
        for (int i = 0; i < bords.length; i += 2) {
            int j = (i + 2) % bords.length;
            float nx = bords[j + 1] - bords[i + 1];
            float ny = bords[i] - bords[j];
            if (nx == 0 && ny == 0) continue;
            float minA = Float.MAX_VALUE, maxA = -Float.MAX_VALUE, minB = Float.MAX_VALUE, maxB = -Float.MAX_VALUE;
            for (int k = 0; k < a.length; k += 2) {
                float pa = a[k] * nx + a[k + 1] * ny;
                float pb = b[k] * nx + b[k + 1] * ny;
                minA = Math.min(minA, pa);
                maxA = Math.max(maxA, pa);
                minB = Math.min(minB, pb);
                maxB = Math.max(maxB, pb);
            }
            if (maxA < minB || maxB < minA) return true;
        }
        return false;
    }
}
