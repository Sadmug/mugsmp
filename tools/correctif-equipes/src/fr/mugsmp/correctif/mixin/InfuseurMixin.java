package fr.mugsmp.correctif.mixin;

import dev.shadowsoffire.apothic_enchanting.table.EnchantmentTableStats;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** L'Infuser de Create: Enchantment Industry plantait le serveur dès sa pose : Apothic Enchanting a changé la lecture des bibliothèques. */
@Pseudo
@Mixin(targets = "plus.dragons.createenchantmentindustry.integration.apothic_enchanting.common.processing.infuser.InfuserBlockEntity", remap = false)
public abstract class InfuseurMixin {
    @Redirect(method = "updateInfusionStats", at = @At(value = "INVOKE", target = "Ldev/shadowsoffire/apothic_enchanting/table/EnchantmentTableStats;gatherStats(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;I)Ldev/shadowsoffire/apothic_enchanting/table/EnchantmentTableStats;"))
    private EnchantmentTableStats mugsmp$bibliotheques(LevelReader monde, BlockPos table, int enchantabilite) {
        return EnchantmentTableStats.gatherStats(monde, table);
    }
}
