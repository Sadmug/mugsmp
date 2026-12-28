package fr.mugsmp.correctif.mixin;

import com.sighs.sophisticatedsorter.utils.ClientUtils;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SortBy;
import net.p3pp3rf1y.sophisticatedinventoryinteractions.client.ScreenInteractionInjector;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Le clic molette triait toujours par nom : il suit l'ordre choisi avec le bouton affiché. */
@Mixin(value = ScreenInteractionInjector.class, remap = false)
public abstract class TriMoletteMixin {
    @Redirect(method = "tryHandleSortKeybind", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lnet/p3pp3rf1y/sophisticatedcore/common/gui/SortBy;NAME:Lnet/p3pp3rf1y/sophisticatedcore/common/gui/SortBy;"))
    private SortBy mugsmp$ordreChoisi() {
        return ClientUtils.getSortBy();
    }
}
