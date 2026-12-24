package fr.mugsmp.correctif.mixin.fluidite;

import java.lang.ref.WeakReference;
import com.Polarice3.Goety.common.entities.hostile.Wight;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Goety cherche son Wight dans 64 blocs trois ou quatre fois par image pour le brouillard. Côté joueur, une fois par tic suffit. */
@Mixin(value = Wight.class, remap = false)
public abstract class WightBrouillardMixin {
    @Unique
    private static WeakReference<Entity> mugsmp$pour = new WeakReference<>(null);
    @Unique
    private static long mugsmp$quand = Long.MIN_VALUE;
    @Unique
    private static WeakReference<Wight> mugsmp$trouve = new WeakReference<>(null);

    @WrapMethod(method = "findWight(Lnet/minecraft/world/entity/Entity;)Lcom/Polarice3/Goety/common/entities/hostile/Wight;")
    private static Wight mugsmp$uneFoisParTic(Entity entite, Operation<Wight> original) {
        if (entite == null || !entite.level().isClientSide) {
            return original.call(entite);
        }
        long tic = entite.level().getGameTime();
        if (mugsmp$pour.get() != entite || mugsmp$quand != tic) {
            mugsmp$trouve = new WeakReference<>(original.call(entite));
            mugsmp$pour = new WeakReference<>(entite);
            mugsmp$quand = tic;
        }
        return mugsmp$trouve.get();
    }
}
