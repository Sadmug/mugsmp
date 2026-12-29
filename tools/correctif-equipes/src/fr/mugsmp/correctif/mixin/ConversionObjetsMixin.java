package fr.mugsmp.correctif.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import fr.mugsmp.correctif.Conversions;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Les minerais en double déjà rangés dans un inventaire ou un coffre : voir Conversions. */
@Mixin(ItemStack.class)
public abstract class ConversionObjetsMixin {
	@ModifyExpressionValue(
		method = "<clinit>",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/core/DefaultedRegistry;holderByNameCodec()Lcom/mojang/serialization/Codec;")
	)
	private static Codec<Holder<Item>> mugsmp$convertir(Codec<Holder<Item>> origine) {
		return Conversions.objets(origine);
	}
}
