package fr.mugsmp.correctif.mixin;

import com.brandon3055.draconicevolution.items.equipment.IModularMelee;
import fr.mugsmp.correctif.CoupUnique;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Épées et bâtons de Draconic Evolution : le module de zone ne part qu'une fois par coup. */
@Mixin(value = IModularMelee.class, remap = false)
interface DraconicZoneMixin {
    @Inject(method = "dealAOEDamage", at = @At("HEAD"), cancellable = true)
    private void mugsmp$uneFois(Player joueur, Entity cible, ItemStack arme, long energie, float degats, double rayon,
                                CallbackInfo ci) {
        if (CoupUnique.DRACONIC.dejaFait(joueur)) ci.cancel();
    }
}
