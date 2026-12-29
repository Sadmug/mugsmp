package fr.mugsmp.correctif;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.BitSet;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

/** Lecture des registres de météorites d'AE2, dont la classe est privée. */
public final class Boussole {
    private static final int PORTEE = 174, REGION = 1024;
    private static final Method REGISTRE;
    private static final Field COUCHES;

    static {
        try {
            Class<?> c = Class.forName("appeng.server.services.compass.CompassRegion");
            REGISTRE = c.getDeclaredMethod("get", ServerLevel.class, int.class, int.class);
            COUCHES = c.getDeclaredField("sections");
            REGISTRE.setAccessible(true);
            COUCHES.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean rienAlentour(ServerLevel monde, ChunkPos ici) {
        try {
            for (int x = Math.floorDiv(ici.x - PORTEE, REGION); x <= Math.floorDiv(ici.x + PORTEE, REGION); x++) {
                for (int z = Math.floorDiv(ici.z - PORTEE, REGION); z <= Math.floorDiv(ici.z + PORTEE, REGION); z++) {
                    Object registre = REGISTRE.invoke(null, monde, x * REGION, z * REGION);
                    for (Object couche : ((Map<?, ?>) COUCHES.get(registre)).values()) {
                        if (!((BitSet) couche).isEmpty()) return false;
                    }
                }
            }
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
