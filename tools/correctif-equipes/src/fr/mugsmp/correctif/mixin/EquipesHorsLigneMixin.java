package fr.mugsmp.correctif.mixin;

import com.mojang.authlib.GameProfile;
import dev.ftb.mods.ftbteams.data.ClientTeamManagerImpl;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * FTB Teams cherche le joueur avec l'identifiant de son compte Minecraft. Sur un
 * serveur hors ligne, le serveur en attribue un autre : un joueur avec un compte
 * payant n'est pas reconnu et l'écran d'équipe ne marche pas. On prend celui
 * donné par le serveur ; en ligne ou en solo, c'est le même.
 */
@Mixin(value = ClientTeamManagerImpl.class, remap = false)
public abstract class EquipesHorsLigneMixin {
    @Redirect(
        method = "initSelfDetails(Ljava/util/UUID;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/User;getProfileId()Ljava/util/UUID;"))
    private UUID mugsmp$identifiantDuServeur(User compte) {
        ClientPacketListener connexion = Minecraft.getInstance().getConnection();
        GameProfile profil = connexion == null ? null : connexion.getLocalGameProfile();
        return profil == null || profil.getId() == null ? compte.getProfileId() : profil.getId();
    }
}
