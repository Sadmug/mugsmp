package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.networking.IGridNode;
import appeng.api.networking.storage.IStorageWatcherNode;
import java.util.Map;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dès qu'un émetteur de niveau surveille un réseau, AE2 recomptait tout son contenu à chaque tick. Un compte
 * tous les cinq ticks suffit ; qui le demande entre-temps l'a toujours à jour. Un réseau avec un demandeur ME ou
 * une passerelle de Create garde son compte à chaque tick : s'ils ne voient pas passer un objet repris aussitôt,
 * ils l'attendent sans fin.
 */
@Pseudo
@Mixin(targets = "appeng.me.service.StorageService", remap = false)
public abstract class StockSurveilleMixin {
    @Shadow private boolean cachedStacksNeedUpdate;
    @Shadow @Final private Map<IGridNode, ?> watchers;
    @Unique private int mugsmp$ticks;

    @Inject(method = "onServerEndTick()V", at = @At(value = "INVOKE", target = "Lappeng/me/service/StorageService;updateCachedStacks()V"), cancellable = true)
    private void mugsmp$unCompteSurCinq(CallbackInfo ci) {
        if (++mugsmp$ticks % 5 == 0) return;
        for (IGridNode noeud : watchers.keySet()) {
            IStorageWatcherNode qui = noeud.getService(IStorageWatcherNode.class);
            if (qui == null) continue;
            String nom = qui.getClass().getName();
            if (!nom.startsWith("appeng.") && !nom.startsWith("com.glodblock.")) return;
        }
        cachedStacksNeedUpdate = true;
        ci.cancel();
    }
}
