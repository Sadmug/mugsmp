package fr.mugsmp.correctif.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractArrow.class)
public interface PerceeFlecheAccessor {
    @Accessor("PIERCE_LEVEL")
    static EntityDataAccessor<Byte> mugsmp$percee() {
        throw new AssertionError();
    }
}
