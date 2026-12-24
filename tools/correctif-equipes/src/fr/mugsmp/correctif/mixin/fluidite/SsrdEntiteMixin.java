package fr.mugsmp.correctif.mixin.fluidite;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * SSRD compare des textes trois fois par entité et par image pour savoir si c'est une
 * machine. La réponse ne dépend que de la classe de l'entité : on la garde.
 */
@Mixin(value = EntityRenderDispatcher.class, priority = 1500, remap = false)
public abstract class SsrdEntiteMixin {
    @Unique
    private final Map<Class<?>, Boolean> mugsmp$machines = new IdentityHashMap<>();

    @WrapMethod(method = "ssd$isSubLevelEntity")
    private boolean mugsmp$machineConnue(Entity entite, Operation<Boolean> original) {
        Boolean connue = this.mugsmp$machines.get(entite.getClass());
        if (connue == null) {
            connue = original.call(entite);
            this.mugsmp$machines.put(entite.getClass(), connue);
        }
        return connue;
    }
}
