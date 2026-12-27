package fr.mugsmp.correctif;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Les boss d'Apotheosis ne brillaient que trois minutes. Leur contour reste maintenant jusqu'à leur mort. */
final class BossVisibles {
    private BossVisibles() {}

    static void arrivee(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof LivingEntity boss
                && boss.getPersistentData().getBoolean("apoth.boss")) {
            boss.setGlowingTag(true);
        }
    }
}
