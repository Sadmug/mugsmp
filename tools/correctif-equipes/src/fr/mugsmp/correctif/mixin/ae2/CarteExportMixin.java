package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingService;
import appeng.api.stacks.AEKey;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.core.definitions.AEItems;
import appeng.me.helpers.MachineSource;
import com.ultramega.ae2importexportcard.config.ServerConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * La carte d'export relançait sans fin le calcul d'une fabrication impossible, et tous les joueurs
 * partageaient le même calcul : le plan de l'un pouvait partir dans le réseau d'un autre.
 * Un calcul par réseau, et cinq secondes d'attente avant de redemander le même objet.
 */
@Pseudo
@Mixin(targets = "appeng.items.tools.powered.WirelessTerminalItem", remap = false, priority = 1500)
public abstract class CarteExportMixin {
    @Unique private static final Map<IGrid, Future<ICraftingPlan>> mugsmp$calculs = new WeakHashMap<>();
    @Unique private static final Map<IGrid, Map<AEKey, Long>> mugsmp$reprises = new WeakHashMap<>();

    @Inject(method = "ae2ImportExportCard$requestCraftingIfPossible", at = @At("HEAD"), cancellable = true)
    private void mugsmp$unCalculParReseau(Level monde, IGrid reseau, AEKey objet, int nombre, IUpgradeInventory cartes, CallbackInfo ci) {
        ci.cancel();
        if (!ServerConfig.allowsExport(objet) || !cartes.isInstalled(AEItems.CRAFTING_CARD)) return;
        ICraftingService service = reseau.getCraftingService();
        if (!service.isCraftable(objet) || service.getRequestedAmount(objet) > 0) return;
        MachineSource source = new MachineSource(reseau::getPivot);
        Future<ICraftingPlan> calcul = mugsmp$calculs.get(reseau);
        if (calcul != null) {
            if (!calcul.isDone()) return;
            mugsmp$calculs.remove(reseau);
            try {
                ICraftingPlan plan = calcul.get();
                if (plan != null && ServerConfig.allowsExport(plan.finalOutput().what())) service.submitJob(plan, null, null, false, source);
            } catch (ExecutionException e) {
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return;
        }
        Map<AEKey, Long> reprises = mugsmp$reprises.computeIfAbsent(reseau, r -> new HashMap<>());
        long maintenant = monde.getGameTime();
        reprises.values().removeIf(quand -> quand <= maintenant);
        if (reprises.putIfAbsent(objet, maintenant + 100) != null) return;
        mugsmp$calculs.put(reseau, service.beginCraftingCalculation(monde, () -> source, objet, nombre, CalculationStrategy.CRAFT_LESS));
    }
}
