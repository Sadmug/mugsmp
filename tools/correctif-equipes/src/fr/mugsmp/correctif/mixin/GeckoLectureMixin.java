package fr.mugsmp.correctif.mixin;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import fr.mugsmp.correctif.VecteursGecko;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "software.bernie.geckolib.loading.json.typeadapter.BakedAnimationsAdapter", remap = false)
public abstract class GeckoLectureMixin {
    @Inject(method = "bakeAnimation", at = @At("HEAD"), require = 0)
    private void mugsmp$valeursFinies(String nom, JsonObject animation,
            JsonDeserializationContext contexte, CallbackInfoReturnable<?> retour) {
        VecteursGecko.corriger(nom, animation);
    }
}
