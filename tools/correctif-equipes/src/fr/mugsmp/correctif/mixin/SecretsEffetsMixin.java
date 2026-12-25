package fr.mugsmp.correctif.mixin;

import java.util.List;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * JEED montre dans JEI tous les objets qui donnent un effet, même ceux que
 * secrets.js cache. On retire donc ceux des mods secrets, potions comprises.
 */
@Mixin(targets = "net.mehvahdjukaar.jeed.common.EffectInfo", remap = false)
public abstract class SecretsEffetsMixin {
    private static final Set<String> MUGSMP$SECRETS = Set.of("mahoutsukai", "dimdoors", "goety");

    @Inject(method = "computeItemProviders", at = @At("RETURN"), cancellable = true)
    private static void mugsmp$cacher(MobEffect effet, CallbackInfoReturnable<List<ItemStack>> retour) {
        List<ItemStack> objets = retour.getReturnValue();
        if (objets != null) {
            retour.setReturnValue(objets.stream().filter(pile -> !mugsmp$secret(pile)).toList());
        }
    }

    private static boolean mugsmp$secret(ItemStack pile) {
        if (MUGSMP$SECRETS.contains(BuiltInRegistries.ITEM.getKey(pile.getItem()).getNamespace())) {
            return true;
        }
        PotionContents potion = pile.get(DataComponents.POTION_CONTENTS);
        return potion != null && potion.potion().flatMap(p -> p.unwrapKey())
            .map(cle -> MUGSMP$SECRETS.contains(cle.location().getNamespace())).orElse(false);
    }
}
