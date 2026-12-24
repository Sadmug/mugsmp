package fr.mugsmp.correctif.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "vazkii.patchouli.common.util.ItemStackUtil", remap = false)
public abstract class YuushyaGuideMixin {
    // Une icône disparue suffit à invalider le livre entier. Conserver les
    // pages et utiliser une icône de livre uniquement pour ces anciens outils.
    @ModifyVariable(method = "deserializeStack", at = @At("HEAD"), argsOnly = true, require = 0)
    private static String mugsmp$icone(String id) {
        if (id == null || !id.startsWith("yuushya:")) return id;
        return switch (id) {
            case "yuushya:get_showblock_item", "yuushya:get_blockstate_item",
                 "yuushya:pos_trans_item", "yuushya:rot_trans_item", "yuushya:scale_trans_item",
                 "yuushya:slot_trans_item", "yuushya:micro_pos_trans_item",
                 "yuushya:get_lit_item", "yuushya:the_encyclopedia" ->
                BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id)) ? id : "minecraft:book";
            default -> id;
        };
    }
}
