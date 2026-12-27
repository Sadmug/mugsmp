package net.tiffit.tconplanner.data;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.tiffit.tconplanner.api.TCTool;
import net.tiffit.tconplanner.util.DummyTinkersStationInventory;
import net.tiffit.tconplanner.util.ModifierStack;
import modernmods.modernfoundry.library.materials.MaterialRegistry;
import modernmods.modernfoundry.library.materials.definition.IMaterial;
import modernmods.modernfoundry.library.materials.definition.MaterialId;
import modernmods.modernfoundry.library.recipe.RecipeResult;
import modernmods.modernfoundry.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import modernmods.modernfoundry.library.recipe.tinkerstation.ITinkerStationRecipe;
import modernmods.modernfoundry.library.tools.SlotType;
import modernmods.modernfoundry.library.tools.definition.ToolDefinition;
import modernmods.modernfoundry.library.tools.definition.module.material.ToolPartsHook;
import modernmods.modernfoundry.library.tools.helper.ToolBuildHandler;
import modernmods.modernfoundry.library.tools.item.IModifiable;
import modernmods.modernfoundry.library.tools.nbt.LazyToolStack;
import modernmods.modernfoundry.library.tools.nbt.MaterialNBT;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;
import modernmods.modernfoundry.library.tools.part.IToolPart;

public class Blueprint {

    public final TCTool tool;
    public final ItemStack toolStack;
    public final IModifiable toolItem;
    public final ToolDefinition toolDefinition;
    public final IToolPart[] parts;
    public final IMaterial[] materials;

    public final Map<SlotType, Integer> creativeSlots = new HashMap<>();

    public ModifierStack modStack = new ModifierStack();

    public Blueprint(TCTool tool){
        this.tool = tool;
        toolStack = tool.getRenderTool();
        toolItem = tool.getModifiable();
        toolDefinition = toolItem.getToolDefinition();
        parts = ToolPartsHook.parts(toolDefinition).toArray(IToolPart[]::new);
        materials = new IMaterial[parts.length];
    }

    public ItemStack createOutput(){
        return createOutput(true);
    }

    public ItemStack createOutput(boolean applyMods){
        if(!isComplete())return ItemStack.EMPTY;
        ItemStack built = ToolBuildHandler.buildItemFromMaterials(toolItem, MaterialNBT.of(materials));
        ToolStack stack = ToolStack.from(built);
        creativeSlots.forEach((slotType, amount) -> stack.getPersistentData().addSlots(slotType, amount));
        if(applyMods) {
            for (ModifierInfo info : modStack.getStack()) {
                stack.addModifier(info.modifier.getId(), 1);
                if (info.count != null) {
                    stack.getPersistentData().addSlots(info.count.type(), -info.count.count());
                }
            }
            modStack.applyIncrementals(stack);
        }
        stack.rebuildStats();
        return stack.createStack();
    }

    public void addCreativeSlot(SlotType type){
        addCreativeSlot(type, 1);
    }

    public void addCreativeSlot(SlotType type, int amount){
        creativeSlots.compute(type, (slotType, val) -> {
            if(val == null)val = 0;
            return val + amount;
        });
    }

    public void removeCreativeSlot(SlotType type){
        addCreativeSlot(type, -1);
    }

    public boolean isComplete(){
        return Arrays.stream(materials).noneMatch(Objects::isNull);
    }

    public Blueprint clone(){
        return fromNBT(toNBT());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Blueprint blueprint = (Blueprint) o;
        return toNBT().equals(blueprint.toNBT());
    }

    public RecipeResult<ItemStack> validate(){
        ToolStack ts = ToolStack.from(createOutput(false));
        RecipeResult<ItemStack> result = null;
        RegistryAccess access = Minecraft.getInstance().level.registryAccess();
        for (ModifierInfo info : modStack.getStack()) {
            IDisplayModifierRecipe recipe = info.recipe;
            RecipeResult<LazyToolStack> rs = ((ITinkerStationRecipe)recipe).getValidatedResult(new DummyTinkersStationInventory(ts.createStack()), access);
            if(rs.hasError()){
                result = RecipeResult.failure(rs.getMessage());
                break;
            }else{
                ts.addModifier(info.modifier.getId(), 1);
                SlotType type = recipe.getSlotType();
                SlotType.SlotCount count = recipe.getSlots();
                if(type != null && count != null){
                    ts.getPersistentData().addSlots(type, -count.count());
                }
            }
        }
        if(result == null) return RecipeResult.pass();
        return result;
    }

    public CompoundTag toNBT(){
        CompoundTag nbt = new CompoundTag();
        nbt.putString("tool", Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(tool.getItem())).toString());

        ListTag matList = new ListTag();
        for(int i = 0; i < materials.length; i++){
            matList.add(StringTag.valueOf(materials[i] == null ? "" : materials[i].getIdentifier().toString()));
        }
        nbt.put("materials", matList);
        nbt.put("modifiers", modStack.toNBT());

        if(!creativeSlots.isEmpty()){
            CompoundTag creativeSlotsNbt = new CompoundTag();
            creativeSlots.forEach((slotType, integer) -> {
                if(integer > 0) {
                    creativeSlotsNbt.putInt(slotType.getName(), integer);
                }
            });
            if(!creativeSlotsNbt.isEmpty()){
                nbt.put("creativeSlots", creativeSlotsNbt);
            }
        }
        return nbt;
    }

    public static Blueprint fromNBT(CompoundTag tag){
        ResourceLocation toolRL = ResourceLocation.parse(tag.getString("tool"));
        Optional<TCTool> optional = TCTool.getTools().stream()
        		.filter(tool -> Objects.equals(BuiltInRegistries.ITEM.getKey(tool.getItem()), toolRL)).findFirst();
        if(!optional.isPresent())return null;
        Blueprint bp = new Blueprint(optional.get());

        ListTag materials = tag.getList("materials", 8);
        for(int i = 0; i < materials.size(); i++){
            String id = materials.getString(i);
            if("".equals(id))continue;
            IMaterial material = MaterialRegistry.getMaterial(new MaterialId(id));
            if(i < bp.materials.length && bp.parts[i].canUseMaterial(material)){
                bp.materials[i] = material;
            }
        }

        CompoundTag modifiers = tag.getCompound("modifiers");
        bp.modStack.fromNBT(modifiers);

        if(tag.contains("creativeSlots")){
            CompoundTag creativeSlotsTag = tag.getCompound("creativeSlots");
            for (String key : creativeSlotsTag.getAllKeys()) {
                SlotType type = SlotType.getIfPresent(key);
                if(type != null){
                    bp.creativeSlots.put(type, creativeSlotsTag.getInt(key));
                }
            }
        }
        return bp;
    }
}