package fr.mugsmp.correctif;

import com.github.alexmodguy.alexscaves.citadel.server.entity.CitadelEntityData;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Le carnet des grottes (Alex's Caves) oubliait toutes ses recherches à la mort. On les recopie sur le nouveau corps. */
final class CarnetGrottes {
    private CarnetGrottes() {}

    static void renaissance(PlayerEvent.Clone event) {
        CompoundTag recherches = CitadelEntityData.getCitadelTag(event.getOriginal());
        if (recherches != null && !recherches.isEmpty()) {
            CitadelEntityData.setCitadelTag(event.getEntity(), recherches.copy());
        }
    }
}
