package appbot.integration.jei;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import appbot.ABBlocks;
import appbot.AppliedBotanics;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import velrondevs.botania.client.integration.jei.ManaPoolRecipeCategory;

@JeiPlugin
public class ABJEIPlugin implements IModPlugin {

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ABBlocks.FLUIX_MANA_POOL.get()),
                ManaPoolRecipeCategory.TYPE);
    }

    @Override
    public ResourceLocation getPluginUid() {
        return AppliedBotanics.id("main");
    }
}
