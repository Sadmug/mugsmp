package fr.mugsmp.correctif.mixin;

import com.google.gson.JsonElement;
import fr.mugsmp.correctif.SuccesRapides;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Les succès qui ne font que débloquer une recette ne sont plus chargés : voir SuccesRapides. */
@Mixin(ServerAdvancementManager.class)
public abstract class SuccesRecettesMixin {
	@ModifyVariable(
		method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
		at = @At("HEAD"),
		argsOnly = true,
		ordinal = 0,
		require = 0
	)
	private Map<ResourceLocation, JsonElement> mugsmp$sansRecettes(Map<ResourceLocation, JsonElement> succes) {
		return SuccesRapides.sansRecettes(succes);
	}
}
