package fr.mugsmp.correctif.mixin;

import dev.shadowsoffire.apotheosis.Apoth;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Create: Enchantment Industry montre dans cette démonstration deux matériaux qu'Apotheosis a renommés : l'ouvrir plantait le jeu. */
@Pseudo
@Mixin(targets = "plus.dragons.createenchantmentindustry.integration.apotheosis.client.ponder.CEIAXPonderScenes", remap = false)
public abstract class PonderRecyclageMixin {
    @Redirect(method = "bulkSalvaging", at = @At(value = "FIELD", target = "Ldev/shadowsoffire/apotheosis/Apoth$Items;RARE_MATERIAL:Lnet/minecraft/core/Holder;"))
    private static Holder<Item> mugsmp$rare() {
        return Apoth.Items.LUMINOUS_CRYSTAL_SHARD;
    }

    @Redirect(method = "lambda$bulkSalvaging$4", at = @At(value = "FIELD", target = "Ldev/shadowsoffire/apotheosis/Apoth$Items;MYTHIC_MATERIAL:Lnet/minecraft/core/Holder;"))
    private static Holder<Item> mugsmp$mythique() {
        return Apoth.Items.GODFORGED_PEARL;
    }
}
