package fr.mugsmp.correctif.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;

public final class RegistresClient {
    private RegistresClient() {
    }

    public static HolderLookup.Provider duMonde() {
        var connexion = Minecraft.getInstance().getConnection();
        return connexion == null ? null : connexion.registryAccess();
    }
}
