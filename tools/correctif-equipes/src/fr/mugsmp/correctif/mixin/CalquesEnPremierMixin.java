package fr.mugsmp.correctif.mixin;

import com.cappleapple.myhudnotyours.client.MyHudNotYoursClient;
import com.cappleapple.myhudnotyours.discovery.GenericLayerInterceptor;
import java.util.function.Consumer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Le décalage doit être posé avant que les autres mods ne dessinent leur version des cœurs ou des effets. */
@Mixin(value = MyHudNotYoursClient.class, remap = false)
abstract class CalquesEnPremierMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE", ordinal = 3,
            target = "Lnet/neoforged/bus/api/IEventBus;addListener(Ljava/util/function/Consumer;)V"))
    private void mugsmp$enPremier(IEventBus bus, Consumer<?> avantCalque) {
        bus.addListener(EventPriority.HIGHEST, false, RenderGuiLayerEvent.Pre.class, GenericLayerInterceptor::onLayerPre);
    }
}
