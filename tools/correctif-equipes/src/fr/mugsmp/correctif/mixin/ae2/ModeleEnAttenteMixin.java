package fr.mugsmp.correctif.mixin.ae2;

import com.extendedae_plus.util.uploadPattern.CtrlQPendingUploadUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/**
 * Un deuxième modèle créé au clavier effaçait le premier s'il attendait encore. Il est maintenant rendu.
 */
@Mixin(value = CtrlQPendingUploadUtil.class, remap = false)
public abstract class ModeleEnAttenteMixin {
    @Inject(method = "beginPendingCtrlQUpload", at = @At("HEAD"))
    private static void mugsmp$rend(ServerPlayer p, ItemStack s, CallbackInfoReturnable<String> cir) {
        if (p != null && CtrlQPendingUploadUtil.hasPendingCtrlQPattern(p)) CtrlQPendingUploadUtil.returnPendingCtrlQPatternToInventory(p);
    }
}
