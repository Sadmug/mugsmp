package fr.mugsmp.correctif.mixin;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Farmer's Delight relit tous les objets du jeu pour chaque recette de planche à découper. On garde la liste des outils par capacité. */
@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.crafting.ingredient.ItemAbilityIngredient", remap = false)
public abstract class CouteauFermierMixin {
    @Unique
    private static final Map<ItemAbility, List<Item>> MUGSMP_OUTILS = new ConcurrentHashMap<>();
    @Shadow
    @Final
    protected ItemAbility itemAbility;

    @Inject(method = "getItems()Ljava/util/stream/Stream;", at = @At("HEAD"), cancellable = true)
    private void mugsmp$outils(CallbackInfoReturnable<Stream<ItemStack>> retour) {
        List<Item> outils = MUGSMP_OUTILS.computeIfAbsent(this.itemAbility, capacite ->
            BuiltInRegistries.ITEM.stream().filter(objet -> new ItemStack(objet).canPerformAction(capacite)).toList());
        retour.setReturnValue(outils.stream().map(ItemStack::new));
    }
}
