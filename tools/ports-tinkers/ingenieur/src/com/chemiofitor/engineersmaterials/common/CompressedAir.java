package com.chemiofitor.engineersmaterials.common;

import com.simibubi.create.content.equipment.armor.BacktankUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Use Create's ordered suppliers, including curios and mounted tanks. Costs are air seconds. */
public final class CompressedAir {
    private CompressedAir() {}

    private static boolean sufficient(List<ItemStack> sources, int cost) {
        int remaining = cost;
        for (var source : sources) {
            remaining -= BacktankUtil.getAir(source);
            if (remaining <= 0) return true;
        }
        return false;
    }

    public static boolean available(LivingEntity wearer, int cost) {
        return cost > 0 && sufficient(BacktankUtil.getAllWithAir(wearer), cost);
    }

    public static boolean spend(LivingEntity wearer, int cost) {
        if (wearer.level().isClientSide || cost <= 0) return false;
        var sources = BacktankUtil.getAllWithAir(wearer);
        if (!sufficient(sources, cost)) return false;
        int remaining = cost;
        for (var source : sources) {
            int amount = Math.min(remaining, BacktankUtil.getAir(source));
            BacktankUtil.consumeAir(wearer, source, amount);
            remaining -= amount;
            if (remaining <= 0) return true;
        }
        return false;
    }
}
