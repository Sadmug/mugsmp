package fr.mugsmp.correctif.mixin.fluidite;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import de.ambertation.wunderlib.configs.AbstractConfig;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * BetterEnd redemande son réglage de couleur d'eau pour chaque bloc d'eau, et WunderLib redécoupe le chemin
 * du réglage à chaque fois : 9 % de la construction du terrain. On retient la réponse jusqu'au prochain changement.
 */
@Mixin(value = AbstractConfig.class, remap = false)
public abstract class ReglagesWunderlibMixin {
    @Unique private volatile Map<Object, JsonElement> mugsmp$lus = new ConcurrentHashMap<>();

    @WrapMethod(method = "getValue(Lde/ambertation/wunderlib/configs/AbstractConfig$ConfigToken;Z)Lcom/google/gson/JsonElement;")
    private JsonElement mugsmp$retenir(AbstractConfig.ConfigToken<?> reglage, boolean creer, Operation<JsonElement> original) {
        // Le constructeur de la classe lit des réglages avant que notre champ existe.
        Map<Object, JsonElement> lus = mugsmp$lus;
        if (lus == null) return original.call(reglage, creer);
        JsonElement valeur = lus.get(reglage);
        if (valeur == null) {
            valeur = original.call(reglage, creer);
            if (valeur != null) lus.put(reglage, valeur);
        }
        return valeur;
    }

    @Inject(method = {"setValue", "removeValue", "loadFromDisc"}, at = @At("RETURN"))
    private void mugsmp$oublier(CallbackInfo ci) {
        mugsmp$lus = new ConcurrentHashMap<>();
    }
}
