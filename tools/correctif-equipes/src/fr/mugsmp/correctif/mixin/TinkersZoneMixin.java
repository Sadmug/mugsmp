package fr.mugsmp.correctif.mixin;

import fr.mugsmp.correctif.CoupUnique;
import modernmods.modernfoundry.library.tools.context.ToolAttackContext;
import modernmods.modernfoundry.library.tools.definition.module.weapon.CircleWeaponAttack;
import modernmods.modernfoundry.library.tools.definition.module.weapon.SweepWeaponAttack;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Épée, fendoir, faux et kama de Tinkers : une seule zone par coup, même quand Better Combat touche dix cibles. */
@Mixin(value = {CircleWeaponAttack.class, SweepWeaponAttack.class}, remap = false)
abstract class TinkersZoneMixin {
    @Unique private static final CoupUnique mugsmp$zone = new CoupUnique();

    @Inject(method = "afterMeleeHit", at = @At("HEAD"), cancellable = true)
    private void mugsmp$uneFois(IToolStackView outil, ToolAttackContext coup, float degats, CallbackInfo ci) {
        Player joueur = coup.getPlayerAttacker();
        if (joueur == null || coup.isProjectile() || coup.isExtraAttack()) return;
        if (mugsmp$zone.dejaFait(joueur)) ci.cancel();
    }
}
