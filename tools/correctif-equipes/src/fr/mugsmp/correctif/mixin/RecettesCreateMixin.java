package fr.mugsmp.correctif.mixin;

import com.google.gson.JsonObject;
import fr.mugsmp.correctif.RecettesCreate;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.latvian.mods.kubejs.recipe.RecipesKubeEvent", remap = false)
public abstract class RecettesCreateMixin {
    @Inject(method = "parseOriginalRecipe", at = @At("HEAD"), require = 0)
    private void mugsmp$avantLecture(JsonObject recette, ResourceLocation id, CallbackInfo ci) {
        switch (id.getNamespace()) {
            case "modulargolems", "garnished", "fruitsdelight", "createframed", "create_sa",
                 "create_vibrant_vaults", "createdieselgenerators" -> RecettesCreate.convertir(recette);
        }
    }
}
