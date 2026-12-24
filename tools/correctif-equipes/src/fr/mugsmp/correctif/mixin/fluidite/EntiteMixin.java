package fr.mugsmp.correctif.mixin.fluidite;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Goety et Iron's Spells fouillent les accessoires avant de regarder si l'entité brûle ou
 * est invisible. On pose d'abord la question gratuite : le résultat est le même.
 */
@Mixin(value = Entity.class, priority = 1500, remap = false)
public abstract class EntiteMixin {
    @Shadow
    private int remainingFireTicks;

    @Shadow
    protected abstract boolean getSharedFlag(int drapeau);

    @Shadow
    public abstract Level level();

    @Shadow
    public abstract boolean isInvisible();

    @WrapMethod(method = "isOnFire")
    private boolean mugsmp$bruleVraiment(Operation<Boolean> original) {
        if (this.remainingFireTicks <= 0) {
            Level monde = this.level();
            if (monde == null || !monde.isClientSide || !this.getSharedFlag(0)) {
                return false;
            }
        }
        return original.call();
    }

    @WrapMethod(method = "isInvisibleTo")
    private boolean mugsmp$invisibleDabord(Player joueur, Operation<Boolean> original) {
        return this.isInvisible() && original.call(joueur);
    }
}
