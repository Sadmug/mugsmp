package fr.mugsmp.correctif.mixin;

import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * À l'arrêt, le jeu libère le terrain avec un temps illimité. Un morceau encore
 * en génération se remet alors en file sans fin, et la génération, qui a besoin
 * de ce même fil, n'avance plus : « Saving world » ne se termine jamais, et la
 * sauvegarde finale n'a pas lieu. Avec un temps limité, la boucle rend la main,
 * la génération se termine, puis l'arrêt continue normalement.
 */
@Mixin(MinecraftServer.class)
public abstract class ArretServeurMixin {
	private static final long MUGSMP_TEMPS_PAR_TOUR = 50_000_000L;

	@ModifyArg(
		method = "stopServer",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;tick(Ljava/util/function/BooleanSupplier;Z)V"),
		index = 0,
		require = 0
	)
	private BooleanSupplier mugsmp$tempsLimite(BooleanSupplier illimite) {
		long fin = System.nanoTime() + MUGSMP_TEMPS_PAR_TOUR;
		return () -> System.nanoTime() - fin < 0L;
	}
}
