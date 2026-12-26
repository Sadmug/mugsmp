package fr.mugsmp.correctif.mixin.fluidite;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Les étoiles de mer, oursins et bouteilles de Spawn se dessinent un par un jusqu'à 64 blocs, par centaines
 * au bord de l'eau : jusqu'à 11 % du temps d'affichage. À 24 blocs, on ne les distingue déjà plus.
 */
@Pseudo
@Mixin(targets = {
    "com.ninni.spawn.client.renderer.block.SeaStarRenderer",
    "com.ninni.spawn.client.renderer.block.SeaUrchinRenderer",
    "com.ninni.spawn.client.renderer.block.ItemInABottleRenderer"
})
public abstract class DecorationsMarinesMixin {
    /** Remplace BlockEntityRenderer.getViewDistance, que Spawn laisse à 64. */
    public int getViewDistance() {
        return 24;
    }
}
