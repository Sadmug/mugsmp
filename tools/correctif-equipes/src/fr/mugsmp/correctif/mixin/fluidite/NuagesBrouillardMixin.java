package fr.mugsmp.correctif.mixin.fluidite;

import me.flashyreese.mods.sodiumextra.client.config.SodiumExtraGameOptions;
import me.flashyreese.mods.sodiumextra.client.fog.FogDistanceHelper;
import me.flashyreese.mods.sodiumextra.client.fog.FogOverrideState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Avant les nuages, Sodium Extra recalcule tout le brouillard (et relance les réactions de tous les mods)
 * alors que celui du terrain vient d'être posé avec les mêmes valeurs. On saute ce second calcul
 * seulement si le joueur n'a touché à aucun réglage de brouillard ; sinon rien ne change.
 */
@Mixin(value = FogOverrideState.class, remap = false)
public abstract class NuagesBrouillardMixin {
    @Inject(method = "whileSettingUpCloudFog", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$dejaRegle(Runnable reglage, CallbackInfo ci) {
        ClientLevel monde = Minecraft.getInstance().level;
        if (monde == null) {
            return;
        }
        SodiumExtraGameOptions.AtmosphericFogSettings r = FogDistanceHelper.getAtmosphericSettings(monde);
        if (r != null && r.cloudFogPercent == 100 && r.distanceChunks == 0 && r.startPercent == 100
                && r.shapeMode == SodiumExtraGameOptions.FogShapeMode.VANILLA) {
            ci.cancel();
        }
    }
}
