package fr.mugsmp.correctif.mixin.fluidite;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;

/** Curios réécrit en texte tous les composants de l'objet cherché, à chaque recherche. Ce texte ne change pas : on le garde. */
@Mixin(value = CurioInventoryCapability.class, remap = false)
public abstract class CuriosCleMixin {
    @Unique
    private static final ThreadLocal<Map<Item, String>> mugsmp$cles = ThreadLocal.withInitial(IdentityHashMap::new);

    @WrapOperation(
        method = "findFirstCurio(Lnet/minecraft/world/item/Item;)Ljava/util/Optional;",
        at = @At(value = "INVOKE", target = "Ltop/theillusivec4/curios/Curios;itemCacheKey(Lnet/minecraft/world/item/ItemStack;)Ljava/lang/String;"))
    private String mugsmp$cleGardee(ItemStack modele, Operation<String> original) {
        return mugsmp$cles.get().computeIfAbsent(modele.getItem(), objet -> original.call(modele));
    }
}
