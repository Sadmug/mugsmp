package com.chemiofitor.engineersmaterials.common;

import com.chemiofitor.engineersmaterials.index.CTModifiers;
import com.google.common.collect.MapMaker;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import modernmods.modernfoundry.library.modifiers.ModifierId;
import modernmods.modernfoundry.library.tools.capability.inventory.ToolInventoryCapability;
import modernmods.modernfoundry.library.tools.item.IModifiable;
import modernmods.modernfoundry.library.tools.nbt.IToolStackView;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;
import modernmods.modernfoundry.tools.data.ModifierIds;

public final class DivingEquipment {
    private DivingEquipment() {}

    public static boolean active(ItemStack stack, ModifierId id) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) return false;
        ToolStack tool = ToolStack.from(stack);
        return !tool.isBroken() && tool.getModifier(id).getLevel() > 0;
    }

    public static boolean netherite(ItemStack stack) {
        return active(stack, ModifierIds.netherite);
    }

    // Same reverse order as ToolContainerScreen, including pockets and other storage.
    public static int mountSlot(IToolStackView tool) {
        int index = 0;
        var entries = tool.getModifierList();
        for (int i = entries.size() - 1; i >= 0; i--) {
            var entry = entries.get(i);
            int size = entry.getHook(ToolInventoryCapability.HOOK).getSlots(tool, entry);
            if (size == 1 && entry.getId().equals(CTModifiers.BACKTANK_MOUNT.id)) return index;
            index += size;
        }
        return -1;
    }

    private record Mount(IItemHandlerModifiable handler, int slot) {
        ItemStack tank() { return handler.getStackInSlot(slot); }
    }

    private static Mount mount(ItemStack chest) {
        if (!active(chest, CTModifiers.BACKTANK_MOUNT.id)) return null;
        int index = mountSlot(ToolStack.from(chest));
        if (index >= 0 && chest.getCapability(Capabilities.ItemHandler.ITEM)
                instanceof IItemHandlerModifiable handler && index < handler.getSlots())
            return new Mount(handler, index);
        return null;
    }

    /** The physical tank remains visible even when it has no air left. */
    public static ItemStack mountedTank(ItemStack chest) {
        Mount mount = mount(chest);
        return mount == null ? ItemStack.EMPTY : mount.tank();
    }

    public static boolean heatReady(ItemStack chest) {
        if (!netherite(chest)) return false;
        ItemStack tank = mountedTank(chest);
        return AllItems.NETHERITE_BACKTANK.isIn(tank) && BacktankUtil.hasAirRemaining(tank);
    }

    // Create mutates supplied stacks. Never expose the handler's cached stack.
    // Weak identity keys let unused air queries expire without retaining players.
    private record Source(ItemStack chest, ItemStack before) {}
    private static final Map<ItemStack, Source> SUPPLIED = new MapMaker().weakKeys().makeMap();

    public static List<ItemStack> supply(LivingEntity wearer) {
        Mount mount = mount(wearer.getItemBySlot(EquipmentSlot.CHEST));
        if (mount == null || mount.tank().isEmpty()) return List.of();
        ItemStack original = mount.tank();
        ItemStack copy = original.copy();
        if (!wearer.level().isClientSide) SUPPLIED.put(copy, new Source(wearer.getItemBySlot(EquipmentSlot.CHEST), original.copy()));
        return List.of(copy);
    }

    public static void consumed(LivingEntity wearer, ItemStack used) {
        if (wearer.level().isClientSide) return;
        Source source = SUPPLIED.remove(used);
        if (source == null || wearer.getItemBySlot(EquipmentSlot.CHEST) != source.chest()) return;
        Mount mount = mount(wearer.getItemBySlot(EquipmentSlot.CHEST));
        // A different tank may have been inserted since this query.
        if (mount != null && ItemStack.matches(mount.tank(), source.before())) {
            mount.handler().setStackInSlot(mount.slot(), used.copy());
        }
    }
}
