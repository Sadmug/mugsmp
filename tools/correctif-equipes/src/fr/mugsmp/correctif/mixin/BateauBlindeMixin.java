package fr.mugsmp.correctif.mixin;

import net.geforcemods.securitycraft.renderers.SecuritySeaBoatRenderer;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * SecurityCraft prépare un bateau blindé pour chaque type de bateau, ceux des autres mods compris.
 * Les radeaux n'ont pas la pièce « water_patch » : le jeu restait bloqué à la fin du chargement.
 * Ses bateaux n'existent qu'en bois du jeu de base, les autres types prennent donc le modèle en chêne.
 */
@Mixin(SecuritySeaBoatRenderer.class)
abstract class BateauBlindeMixin {
    @ModifyVariable(method = "createBoatModel", at = @At("HEAD"), argsOnly = true)
    private Boat.Type mugsmp$boisDuJeu(Boat.Type type) {
        boolean duJeu = type == Boat.Type.OAK || type == Boat.Type.SPRUCE || type == Boat.Type.BIRCH
            || type == Boat.Type.JUNGLE || type == Boat.Type.ACACIA || type == Boat.Type.CHERRY
            || type == Boat.Type.DARK_OAK || type == Boat.Type.MANGROVE || type == Boat.Type.BAMBOO;
        return duJeu ? type : Boat.Type.OAK;
    }
}
