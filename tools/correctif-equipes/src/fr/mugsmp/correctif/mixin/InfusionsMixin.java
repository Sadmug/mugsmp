package fr.mugsmp.correctif.mixin;

import com.Polarice3.Goety.common.effects.brew.BrewEffects;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Le mod refait sa liste d'infusions (il relit tous les objets du jeu) à chaque ingrédient, chaque fiole lue et chaque page de son livre. On lui donne la liste déjà faite. */
@Pseudo
@Mixin(targets = {
    "com.Polarice3.Goety.common.blocks.entities.BrewCauldronBlockEntity",
    "com.Polarice3.Goety.common.effects.brew.BrewEffectInstance",
    "com.Polarice3.Goety.compat.patchouli.BrewingCatalystProcessor",
    "com.Polarice3.Goety.compat.patchouli.BrewingSacrificeProcessor"
}, remap = false)
public abstract class InfusionsMixin {
    @Redirect(method = "*", at = @At(value = "NEW", target = "()Lcom/Polarice3/Goety/common/effects/brew/BrewEffects;"))
    private static BrewEffects mugsmp$listeUnique() {
        // La première lecture remplit la liste : une seule à la fois, sinon un autre fil la verrait à moitié pleine.
        synchronized (BrewEffects.class) {
            BrewEffects.INSTANCE.getModifier(Items.AIR);
        }
        return BrewEffects.INSTANCE;
    }
}
