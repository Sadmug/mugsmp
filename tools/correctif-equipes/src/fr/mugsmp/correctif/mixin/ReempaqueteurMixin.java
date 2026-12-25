package fr.mugsmp.correctif.mixin;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.repackager.PackageRepackageHelper;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import fr.mugsmp.correctif.ColisComplets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Le réempaqueteur sortait un colis de fabrication même quand il manquait des
 * ingrédients : objets gratuits. Il ne sort plus que les recettes complètes ;
 * le reste des objets reçus repart dans des colis ordinaires.
 */
@Mixin(value = PackageRepackageHelper.class, remap = false)
public abstract class ReempaqueteurMixin {
    @Inject(method = "repackBasedOnRecipes", at = @At("HEAD"), cancellable = true)
    private void mugsmp$colisComplets(InventorySummary recu, PackageOrderWithCrafts commande, String adresse,
                                      RandomSource hasard, CallbackInfoReturnable<List<BigItemStack>> retour) {
        List<BigItemStack> colis = new ArrayList<>();
        for (PackageOrderWithCrafts.CraftingEntry recette : commande.orderedCrafts()) {
            List<BigItemStack> plan = recette.pattern().stacks();
            List<ItemStack> ingredients = new ArrayList<>();
            for (BigItemStack place : plan) {
                if (!place.stack.isEmpty()) {
                    ingredients.add(place.stack);
                }
            }
            int nombre = ColisComplets.compter(recette.count(), ingredients, recu::getCountOf, recu::add);
            if (nombre <= 0) {
                continue;
            }
            ItemStackHandler contenu = new ItemStackHandler(PackageItem.SLOTS);
            for (int place = 0; place < Math.min(plan.size(), contenu.getSlots()); place++) {
                contenu.setStackInSlot(place, plan.get(place).stack.copyWithCount(1));
            }
            ItemStack boite = PackageItem.containing(contenu);
            PackageItem.setOrder(boite, hasard.nextInt(), 0, true, 0, true,
                PackageOrderWithCrafts.singleRecipe(plan));
            colis.add(new BigItemStack(boite, nombre));
        }
        retour.setReturnValue(colis);
    }
}
