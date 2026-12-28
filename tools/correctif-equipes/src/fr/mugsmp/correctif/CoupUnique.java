package fr.mugsmp.correctif;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;

/**
 * Better Combat frappe chaque cible d'un même coup l'une après l'autre. Les armes qui ont déjà leurs
 * propres dégâts de zone les relançaient à chaque cible : on ne garde que la première fois.
 */
public final class CoupUnique {
    public static final CoupUnique DRACONIC = new CoupUnique();

    private final Map<Player, Integer> derniers = Collections.synchronizedMap(new WeakHashMap<>());

    /** Vrai si ce joueur a déjà déclenché la zone pendant ce tick. */
    public boolean dejaFait(Player joueur) {
        Integer avant = derniers.put(joueur, joueur.tickCount);
        return avant != null && avant == joueur.tickCount;
    }
}
