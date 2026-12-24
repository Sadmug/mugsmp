package fr.mugsmp.correctif.mixin;

import net.neoforged.fml.event.config.ModConfigEvent;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.talhanation.smallships.neoforge.common.CommonModBus", remap = false)
public abstract class SmallShipsConfigMixin {
    // NeoForge a déjà chargé les valeurs reçues du serveur. La migration TOML
    // de Small Ships 2.0.2 ne s'applique qu'aux fichiers présents sur disque.
    @Inject(method = "initRegisterConfigs", at = @At("HEAD"), cancellable = true, require = 0)
    private static void mugsmp$fichiersSeulement(ModConfigEvent event, CallbackInfo ci) {
        try {
            event.getConfig().getFullPath();
        } catch (IllegalStateException sansFichier) {
            ci.cancel();
        }
    }
}
