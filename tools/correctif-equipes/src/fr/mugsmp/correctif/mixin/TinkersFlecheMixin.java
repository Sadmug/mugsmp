package fr.mugsmp.correctif.mixin;

import modernmods.modernfoundry.tools.entity.ModifiableArrow;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Quatre mods du pack rendent setPierceLevel public : la flèche de Tinkers s'appelait alors
 * elle-même sans fin et faisait planter le serveur. La valeur est écrite directement.
 */
@Mixin(ModifiableArrow.class)
abstract class TinkersFlecheMixin {
    @Redirect(method = "setPierceLevel", at = @At(value = "INVOKE", target = "Lmodernmods/modernfoundry/tools/entity/ModifiableArrow$AbstractArrowAccess;setPierceLevel(Lnet/minecraft/world/entity/projectile/AbstractArrow;B)V"))
    private void mugsmp$percee(AbstractArrow fleche, byte niveau) {
        fleche.getEntityData().set(PerceeFlecheAccessor.mugsmp$percee(), niveau);
    }
}
