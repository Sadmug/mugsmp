package fr.mugsmp.correctif.mixin;

import java.nio.file.Path;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PathPackResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le fichier "kopia" est identique au PNG valide du même dossier (Legendary Monsters 2.2.4). */
@Mixin(value = PathPackResources.class, remap = false)
public abstract class PaladinRessourcesMixin {
    @Inject(method = "lambda$listPath$5", at = @At("HEAD"), cancellable = true, require = 0)
    private static void mugsmp$ignorerDoublon(Path racine, String domaine,
            PackResources.ResourceOutput sortie, Path fichier, CallbackInfo ci) {
        if ("legendary_monsters".equals(domaine)
                && "posessed_paladin — kopia.png".equals(fichier.getFileName().toString())
                && fichier.endsWith("textures/entity/posessed_paladin/old/posessed_paladin — kopia.png")) {
            ci.cancel();
        }
    }
}
