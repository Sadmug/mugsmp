package fr.mugsmp.correctif.mixin;

import java.util.Set;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.config.IIngredientFilterConfig;
import mezz.jei.gui.ingredients.IListElement;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * JEI écrit l'infobulle de TOUS les objets à chaque connexion pour pouvoir chercher dedans (8,6 s).
 * On la garde seulement là où elle sert : livres enchantés, parchemins, disques, modèles de forge, motifs de bannière,
 * c'est-à-dire les objets qui portent tous le même nom et ne se distinguent que par leur infobulle.
 */
@Pseudo
@Mixin(targets = "mezz.jei.gui.ingredients.ListElementInfo", remap = false)
public abstract class JeiInfobullesMixin {
    @Shadow
    @Final
    private IListElement<?> element;

    @Inject(method = "getTooltipStrings", at = @At("HEAD"), cancellable = true)
    private void mugsmp$seulementUtiles(IIngredientFilterConfig reglages, IIngredientManager objets, CallbackInfoReturnable<Set<String>> retour) {
        boolean utile = this.element.getTypedIngredient().getIngredient() instanceof ItemStack pile
            && (!pile.isComponentsPatchEmpty() || pile.has(DataComponents.JUKEBOX_PLAYABLE)
                || pile.getItem() instanceof SmithingTemplateItem || pile.getItem() instanceof BannerPatternItem);
        if (!utile) retour.setReturnValue(Set.of());
    }
}
