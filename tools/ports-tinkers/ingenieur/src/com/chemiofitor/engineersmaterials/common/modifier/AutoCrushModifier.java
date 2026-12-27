package com.chemiofitor.engineersmaterials.common.modifier;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import modernmods.modernfoundry.common.recipe.RecipeCacheInvalidator;
import modernmods.modernfoundry.library.modifiers.ModifierEntry;
import modernmods.modernfoundry.library.modifiers.ModifierHooks;
import modernmods.modernfoundry.library.modifiers.hook.behavior.ProcessLootModifierHook;
import modernmods.modernfoundry.library.modifiers.hook.build.ToolStatsModifierHook;
import modernmods.modernfoundry.library.modifiers.impl.NoLevelsModifier;
import modernmods.modernfoundry.library.module.ModuleHookMap;
import modernmods.modernfoundry.library.tools.helper.ToolDamageUtil;
import modernmods.modernfoundry.library.tools.nbt.IToolContext;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;
import modernmods.modernfoundry.library.tools.stat.ModifierStatsBuilder;
import modernmods.modernfoundry.library.tools.stat.ToolStats;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public class AutoCrushModifier extends NoLevelsModifier implements ProcessLootModifierHook, ToolStatsModifierHook {
    private final Cache<Item, Optional<AbstractCrushingRecipe>> recipeCache = CacheBuilder.newBuilder().maximumSize(64).build();

    public AutoCrushModifier() {
        RecipeCacheInvalidator.addReloadListener(client -> {
            if (!client) recipeCache.invalidateAll();
        });
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROCESS_LOOT, ModifierHooks.TOOL_STATS);
    }

    private static Optional<AbstractCrushingRecipe> findRecipe(ItemStack stack, Level world) {
        RecipeInput input = new SingleRecipeInput(stack);
        Optional<RecipeHolder<AbstractCrushingRecipe>> recipe = AllRecipeTypes.CRUSHING.find(input, world);
        if (recipe.isEmpty()) recipe = AllRecipeTypes.MILLING.find(input, world);
        return recipe.map(RecipeHolder::value);
    }

    private Optional<AbstractCrushingRecipe> findCachedRecipe(ItemStack stack, Level world) {
        if (!stack.getComponentsPatch().isEmpty()) return findRecipe(stack, world);
        try {
            return recipeCache.get(stack.getItem(), () -> findRecipe(stack, world));
        } catch (ExecutionException e) {
            return Optional.empty();
        }
    }

    @Override
    public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot, LootContext context) {
        Level world = context.getLevel();
        List<ItemStack> crushedLoot = new ArrayList<>();
        int crushedCount = 0;
        for (ItemStack original : generatedLoot) {
            var recipe = findCachedRecipe(original, world);
            if (original.isEmpty() || recipe.isEmpty()) {
                crushedLoot.add(original);
                continue;
            }
            crushedCount++;
            for (ItemStack result : recipe.get().rollResults(world.random)) {
                // Une pile de plus de 99 objets ne peut pas être enregistrée en 1.21.
                for (int left = result.getCount() * original.getCount(); left > 0; left -= result.getMaxStackSize()) {
                    crushedLoot.add(result.copyWithCount(Math.min(left, result.getMaxStackSize())));
                }
            }
        }
        if (crushedCount > 0) {
            ToolDamageUtil.damage(tool, 5 * crushedCount, null, null);
            generatedLoot.clear();
            generatedLoot.addAll(crushedLoot);
        }
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        builder.multiplier(ToolStats.MINING_SPEED, 0.75F);
        builder.multiplier(ToolStats.USE_ITEM_SPEED, 0.75F);
    }
}
