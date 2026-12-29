package fr.mugsmp.correctif.mixin.ae2;

import com.extendedae_plus.content.wireless.WirelessTransceiverBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/**
 * Tous les émetteurs neufs partaient sur la fréquence 1 : en rejoignant une équipe, leurs liens se mélangeaient.
 * Un émetteur neuf n'est sur aucune fréquence, il faut lui en choisir une.
 */
@Mixin(value = WirelessTransceiverBlockEntity.class, remap = false)
public abstract class FrequenceMixin { @Shadow private long frequency; @Inject(method = "<init>", at = @At("TAIL")) private void mugsmp$aucune(BlockPos p, BlockState s, CallbackInfo ci) { frequency = 0; } }
