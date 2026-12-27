package fr.mugsmp.correctif.mixin;

import com.github.alexthe666.alexsmobs.entity.EntityUnderminer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Le sous-mineur d'Alex's Mobs n'accepte que le type de dégâts « magie » pur. Une potion lancée
 * fait de la « magie indirecte » : il y était donc insensible, et sa pioche impossible à obtenir.
 * On accepte toute la famille des dégâts magiques, comme l'annonce le dictionnaire animal.
 */
@Mixin(EntityUnderminer.class)
abstract class SousMineurMagieMixin {
    @ModifyExpressionValue(method = "isInvulnerableTo", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/resources/ResourceKey;)Z"))
    private boolean mugsmp$touteMagie(boolean magiePure, @Local(argsOnly = true) DamageSource source) {
        return magiePure || source.is(Tags.DamageTypes.IS_MAGIC);
    }
}
