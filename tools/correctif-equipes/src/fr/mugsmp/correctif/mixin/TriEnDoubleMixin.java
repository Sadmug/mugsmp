package fr.mugsmp.correctif.mixin;

import fr.mugsmp.correctif.client.TriEnDouble;
import java.util.Optional;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.p3pp3rf1y.sophisticatedinventoryinteractions.client.layout.AnchorLayoutService;
import net.p3pp3rf1y.sophisticatedinventoryinteractions.common.slots.SlotRegions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sophisticated Inventory Interactions et Sophisticated Sorter posent leurs boutons au même endroit.
 * Quand le second est là, le premier n'affiche rien. Ses touches (clic molette, crochets) marchent toujours.
 */
@Mixin(value = AnchorLayoutService.class, remap = false)
public abstract class TriEnDoubleMixin {
    @Inject(method = "getLayout", at = @At("HEAD"), cancellable = true)
    private void mugsmp$coffre(AbstractContainerScreen<?> ecran, SlotRegions cases, AnchorLayoutService.ContainerControls boutons,
                               CallbackInfoReturnable<Optional<AnchorLayoutService.AnchorLayout>> retour) {
        if (TriEnDouble.dejaLa(ecran)) retour.setReturnValue(Optional.empty());
    }

    @Inject(method = "getPlayerOnlySortLayout", at = @At("RETURN"), cancellable = true)
    private void mugsmp$inventaire(AbstractContainerScreen<?> ecran, SlotRegions cases,
                                   CallbackInfoReturnable<Optional<AnchorLayoutService.PlayerSortLayout>> retour) {
        retour.getReturnValue().ifPresent(place -> {
            if (TriEnDouble.dejaLa(ecran) || TriEnDouble.surUneCase(ecran, place.playerSortX(), place.playerSortY())) {
                retour.setReturnValue(Optional.empty());
            }
        });
    }
}
