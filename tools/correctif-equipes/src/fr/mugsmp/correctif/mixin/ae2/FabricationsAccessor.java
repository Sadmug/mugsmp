package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.crafting.IPatternDetails;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
/**
 * Voir RecyclageMixin.
 */
@Mixin(value = appeng.crafting.inv.CraftingSimulationState.class, remap = false)
public interface FabricationsAccessor { @Accessor("crafts") Map<IPatternDetails, Long> mugsmp$crafts(); }
