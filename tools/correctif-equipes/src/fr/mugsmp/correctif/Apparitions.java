package fr.mugsmp.correctif;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Créatures qui n'apparaissent pas encore toutes seules. La liste vient de
 * paliers.js. Un monstre bloqué sort du tirage, donc un autre prend sa place :
 * il y en a autant la nuit. Bâtiments, générateurs, rituels, œufs et commandes
 * ne sont pas concernés.
 */
public final class Apparitions {
    private static final Logger JOURNAL = LoggerFactory.getLogger("MugSMP Correctif");
    private static volatile Set<EntityType<?>> bloquees = Set.of();

    private Apparitions() {
    }

    /** Remplace la liste. Identifiants séparés par des espaces. Renvoie le nombre de créatures reconnues. */
    public static int bloquer(String identifiants) {
        Set<EntityType<?>> liste = new HashSet<>();
        for (String identifiant : identifiants.trim().split("\\s+")) {
            if (identifiant.isEmpty()) {
                continue;
            }
            ResourceLocation cle = ResourceLocation.tryParse(identifiant);
            if (cle != null && BuiltInRegistries.ENTITY_TYPE.containsKey(cle)) {
                liste.add(BuiltInRegistries.ENTITY_TYPE.get(cle));
            } else {
                JOURNAL.warn("Créature inconnue dans les paliers : {}", identifiant);
            }
        }
        bloquees = Set.copyOf(liste);
        return liste.size();
    }

    static void tirage(LevelEvent.PotentialSpawns event) {
        Set<EntityType<?>> liste = bloquees;
        if (liste.isEmpty()) {
            return;
        }
        List<SpawnerData> aRetirer = null;
        for (SpawnerData ligne : event.getSpawnerDataList()) {
            if (liste.contains(ligne.type)) {
                if (aRetirer == null) {
                    aRetirer = new java.util.ArrayList<>();
                }
                aRetirer.add(ligne);
            }
        }
        if (aRetirer != null) {
            aRetirer.forEach(event::removeSpawnerData);
        }
    }

    /** Hordes, patrouilles et apparitions que certains mods font sans passer par le tirage. */
    static void arrivee(FinalizeSpawnEvent event) {
        MobSpawnType origine = event.getSpawnType();
        if (origine != MobSpawnType.NATURAL && origine != MobSpawnType.PATROL
            && origine != MobSpawnType.CHUNK_GENERATION) {
            return;
        }
        if (bloquees.contains(event.getEntity().getType())) {
            event.setSpawnCancelled(true);
        }
    }
}
