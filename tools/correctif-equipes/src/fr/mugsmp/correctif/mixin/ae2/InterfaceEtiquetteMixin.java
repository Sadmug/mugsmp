package fr.mugsmp.correctif.mixin.ae2;

import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** L'interface par étiquette relisait tout le réseau pour chaque case lue par un tuyau : une fois par tick suffit. */
@Pseudo
@Mixin(targets = "com.extendedae_plus.content.ae2.TagInventoryMEInterfaceBlockEntity", remap = false)
public abstract class InterfaceEtiquetteMixin {
    @Unique private List<?> mugsmp$liste;
    @Unique private long mugsmp$tick = -1;

    @Inject(method = "collectMatchingItems()Ljava/util/List;", at = @At("HEAD"), cancellable = true)
    private void mugsmp$dejaLue(CallbackInfoReturnable<List<?>> cir) {
        var monde = ((BlockEntity) (Object) this).getLevel();
        if (mugsmp$liste != null && monde != null && monde.getGameTime() == mugsmp$tick) cir.setReturnValue(mugsmp$liste);
    }

    @Inject(method = "collectMatchingItems()Ljava/util/List;", at = @At("RETURN"))
    private void mugsmp$retenir(CallbackInfoReturnable<List<?>> cir) {
        var monde = ((BlockEntity) (Object) this).getLevel();
        if (monde == null) return;
        mugsmp$liste = cir.getReturnValue();
        mugsmp$tick = monde.getGameTime();
    }

    @Inject(method = "setTagFilters(Ljava/lang/String;Ljava/lang/String;)V", at = @At("TAIL"))
    private void mugsmp$filtreChange(String voulus, String refuses, CallbackInfo ci) {
        mugsmp$liste = null;
    }
}
