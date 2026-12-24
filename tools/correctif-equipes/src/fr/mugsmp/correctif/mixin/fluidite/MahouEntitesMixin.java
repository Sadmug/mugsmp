package fr.mugsmp.correctif.mixin.fluidite;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import stepsword.mahoutsukai.render.RenderUtils;

/** Mahou Tsukai recopie toutes les entités deux fois par image pour y chercher les siennes. On ne lui donne que les siennes. */
@Mixin(value = RenderUtils.class, remap = false)
public abstract class MahouEntitesMixin {
    @Unique
    private static final Map<Class<?>, Boolean> mugsmp$siennes = new HashMap<>();

    @Redirect(
        method = {"entityRenders", "faeRenders"},
        at = @At(value = "INVOKE", target = "Lstepsword/mahoutsukai/proxy/ClientProxy;getAllEntities(Lnet/minecraft/client/multiplayer/ClientLevel;)Ljava/util/HashSet;"))
    private static HashSet<Entity> mugsmp$lesSiennes(ClientLevel monde) {
        HashSet<Entity> siennes = new HashSet<>();
        if (monde != null) {
            for (Entity entite : monde.entitiesForRendering()) {
                if (mugsmp$siennes.computeIfAbsent(entite.getClass(), c -> c.getName().startsWith("stepsword.mahoutsukai."))) {
                    siennes.add(entite);
                }
            }
        }
        return siennes;
    }
}
