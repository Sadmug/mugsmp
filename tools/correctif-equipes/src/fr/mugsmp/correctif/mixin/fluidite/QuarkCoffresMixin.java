package fr.mugsmp.correctif.mixin.fluidite;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/**
 * Quark refait l'outil qui dessine ses coffres en objet (et huit blocs avec lui) à chaque image
 * et pour chaque coffre affiché dans un menu. On garde le premier.
 */
@Pseudo
@Mixin(targets = {
    "org.violetmoon.quark.content.building.module.VariantChestsModule$Client$1",
    "org.violetmoon.quark.content.building.module.VariantChestsModule$Client$2"
}, remap = false)
public abstract class QuarkCoffresMixin {
    @Unique private BlockEntityWithoutLevelRenderer mugsmp$dessin;

    @WrapMethod(method = "getBEWLR")
    private BlockEntityWithoutLevelRenderer mugsmp$garderLeDessin(Operation<BlockEntityWithoutLevelRenderer> original) {
        if (mugsmp$dessin == null) {
            mugsmp$dessin = original.call();
        }
        return mugsmp$dessin;
    }
}
