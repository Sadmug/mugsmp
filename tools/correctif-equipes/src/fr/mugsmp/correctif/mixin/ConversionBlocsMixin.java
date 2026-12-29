package fr.mugsmp.correctif.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import fr.mugsmp.correctif.Conversions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Les minerais en double déjà posés sur la carte : voir Conversions. */
@Mixin(BlockState.class)
public abstract class ConversionBlocsMixin {
	@ModifyExpressionValue(
		method = "<clinit>",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/core/DefaultedRegistry;byNameCodec()Lcom/mojang/serialization/Codec;")
	)
	private static Codec<Block> mugsmp$convertir(Codec<Block> origine) {
		return Conversions.blocs(origine);
	}
}
