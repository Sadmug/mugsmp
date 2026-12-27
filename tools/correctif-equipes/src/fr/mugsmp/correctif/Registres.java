package fr.mugsmp.correctif;

import fr.mugsmp.correctif.client.RegistresClient;
import net.minecraft.core.HolderLookup;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Registres du monde en cours, enchantements compris. Null hors d'un monde. */
public final class Registres {
    private Registres() {
    }

    public static HolderLookup.Provider duMonde() {
        var serveur = ServerLifecycleHooks.getCurrentServer();
        if (serveur != null) return serveur.registryAccess();
        return FMLEnvironment.dist.isClient() ? RegistresClient.duMonde() : null;
    }
}
