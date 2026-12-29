package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.*;
import appeng.crafting.*;
import appeng.crafting.inv.CraftingSimulationState;
import com.extendedae_plus.api.smartDoubling.ISmartDoublingAwarePattern;
import com.extendedae_plus.util.crafting.StrictMolecularAssemblerPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/**
 * Une recette qui rend l'un de ses ingrédients était groupée d'un coup et demandait tout son stock d'avance : la
 * fabrication attendait pour toujours.
 */
@Mixin(value = CraftingSimulationState.class, priority = 900, remap = false)
public abstract class RecyclageMixin {
    @Inject(method = "buildCraftingPlan", at = @At("HEAD"))
    private static void mugsmp$recyclage(CraftingSimulationState s, CraftingCalculation c, long n, CallbackInfoReturnable<CraftingPlan> cir) {
        for (IPatternDetails d : ((FabricationsAccessor) (Object) s).mugsmp$crafts().keySet()) if (d instanceof ISmartDoublingAwarePattern a && !(d instanceof StrictMolecularAssemblerPattern) && a.eap$allowScaling()) boucle:
            for (var in : d.getInputs()) for (GenericStack g : in.getPossibleInputs()) for (GenericStack o : d.getOutputs()) if (o.what().equals(g.what())) { a.eap$setAllowScaling(false); break boucle; }
    }
}
