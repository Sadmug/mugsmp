package fr.mugsmp.correctif.mixin;

import java.util.stream.Stream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** JEI fabrique une page « objet + livre enchanté » pour chaque objet et chaque enchantement : 50 000 pages. On garde seulement les réparations. */
@Pseudo
@Mixin(targets = "mezz.jei.library.plugins.vanilla.anvil.AnvilRecipeMaker", remap = false)
public abstract class JeiEnclumeMixin {
    @Inject(method = "getBookEnchantmentRecipes()Ljava/util/stream/Stream;", at = @At("HEAD"), cancellable = true)
    private void mugsmp$sansLivres(CallbackInfoReturnable<Stream<?>> retour) {
        retour.setReturnValue(Stream.empty());
    }
}
