package fr.mugsmp.correctif.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import fr.mugsmp.correctif.SuccesRapides;
import java.util.function.Function;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Le fichier de succès d'un joueur se lit sans geler le serveur : voir SuccesRapides. */
@Mixin(targets = "net.minecraft.server.PlayerAdvancements$Data")
public abstract class SuccesLectureMixin {
	@SuppressWarnings({"rawtypes", "unchecked"})
	@WrapOperation(
		method = "<clinit>",
		at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/codecs/UnboundedMapCodec;xmap(Ljava/util/function/Function;Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;"),
		require = 0
	)
	private static Codec mugsmp$lectureRapide(UnboundedMapCodec origine, Function lire, Function ecrire, Operation<Codec> normal) {
		return SuccesRapides.lecture(origine).xmap(lire, ecrire);
	}
}
