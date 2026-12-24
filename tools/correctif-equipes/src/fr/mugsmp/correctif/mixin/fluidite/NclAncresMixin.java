package fr.mugsmp.correctif.mixin.fluidite;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.naocraftlab.skins.compat.client.resourcelocation.skinlookup.PreviewModelAnchors;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * NCL Skins fabrique six cubes de repère à chaque couche dessinée d'un joueur (environ
 * 56 couches). Il n'existe que sept cubes différents et ils ne changent jamais : on les garde.
 */
@Mixin(value = PreviewModelAnchors.class, remap = false)
public abstract class NclAncresMixin {
    @Unique
    private static final Map<List<Float>, ModelPart.Cube> mugsmp$cubes = new HashMap<>();

    @WrapMethod(method = "cube")
    private static ModelPart.Cube mugsmp$garderLeCube(float x, float y, float z, float largeur, float hauteur, float profondeur, Operation<ModelPart.Cube> original) {
        List<Float> cle = List.of(x, y, z, largeur, hauteur, profondeur);
        ModelPart.Cube cube = mugsmp$cubes.get(cle);
        if (cube == null) {
            cube = original.call(x, y, z, largeur, hauteur, profondeur);
            mugsmp$cubes.put(cle, cube);
        }
        return cube;
    }
}
