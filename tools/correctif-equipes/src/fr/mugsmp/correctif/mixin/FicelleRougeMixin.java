package fr.mugsmp.correctif.mixin;

import fr.mugsmp.correctif.ConteneurRelie;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velrondevs.botania.capability.RedStringContainerCapProvider;
import velrondevs.botania.common.block.block_entity.red_string.RedStringContainerBlockEntity;

/**
 * Le conteneur à ficelle rouge de Botania donnait l'inventaire du coffre relié tel quel. Après le remplacement de ce
 * coffre, une trémie continuait à vider ou à remplir l'ancien : objets perdus, ou en double.
 */
@Mixin(value = RedStringContainerCapProvider.class, remap = false)
abstract class FicelleRougeMixin {
    @Inject(method = "getItemHandler", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$toujoursLeBonCoffre(RedStringContainerBlockEntity conteneur, Direction cote,
                                                   CallbackInfoReturnable<IItemHandler> cir) {
        cir.setReturnValue(new ConteneurRelie(conteneur, cote));
    }
}
