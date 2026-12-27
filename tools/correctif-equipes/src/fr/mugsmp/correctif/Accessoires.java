package fr.mugsmp.correctif;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.slot.SlotReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Les accessoires s'équipent d'un clic droit, et reviennent à leur place quand on casse sa tombe. */
public final class Accessoires {
    /** Certains emplacements viennent d'un autre accessoire et n'ouvrent qu'un instant plus tard. */
    private static final int ATTENTE = 20;

    private static final Map<UUID, Reste> RESTES = new HashMap<>();
    private static final ClassValue<Boolean> CLIC_DROIT_PROPRE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                return type.getMethod("use", Level.class, Player.class, InteractionHand.class).getDeclaringClass() != Item.class;
            } catch (ReflectiveOperationException | LinkageError e) {
                return true;
            }
        }
    };

    private Accessoires() {}

    private static final class Reste {
        final List<ItemStack> objets = new ArrayList<>();
        int ticks = ATTENTE;
    }

    /** Un objet qui fait déjà quelque chose au clic droit (sac, nourriture, bloc) garde son usage. */
    static void clicDroit(PlayerInteractEvent.RightClickItem event) {
        Player joueur = event.getEntity();
        ItemStack objet = event.getItemStack();
        if (event.getHand() != InteractionHand.MAIN_HAND || objet.isEmpty() || joueur.isSpectator() || joueur.isShiftKeyDown()
                || objet.getItem() instanceof BlockItem || objet.has(DataComponents.FOOD)
                || CLIC_DROIT_PROPRE.get(objet.getItem().getClass())) return;
        AccessoriesCapability porte = AccessoriesCapability.get(joueur);
        if (porte == null) return;
        var place = porte.canEquipAccessory(objet, true);
        if (place == null) return;
        AccessoriesAPI.getOrDefaultAccessory(objet).onEquipFromUse(objet, place.left());
        ItemStack main = objet.copy();
        ItemStack ancien = place.second().equipStack(main).orElse(ItemStack.EMPTY);
        if (main.isEmpty()) {
            main = ancien;
        } else if (!ancien.isEmpty() && !joueur.level().isClientSide && !joueur.getInventory().add(ancien)) {
            joueur.drop(ancien, false);
        }
        joueur.setItemInHand(event.getHand(), main);
        event.setCancellationResult(InteractionResult.sidedSuccess(joueur.level().isClientSide));
        event.setCanceled(true);
    }

    /** Vide de la liste ce qui a trouvé un emplacement libre. Le reste suit le chemin normal vers l'inventaire. */
    public static void depuisTombe(Player joueur, List<ItemStack> objets) {
        AccessoriesCapability porte = AccessoriesCapability.get(joueur);
        if (porte == null) return;
        Reste reste = new Reste();
        for (ItemStack objet : objets) {
            equiper(porte, objet, objet.getCount());
            if (!objet.isEmpty()) reste.objets.add(objet.copy());
        }
        if (!reste.objets.isEmpty()) RESTES.put(joueur.getUUID(), reste);
    }

    static void tick(PlayerTickEvent.Post event) {
        Player joueur = event.getEntity();
        if (RESTES.isEmpty() || joueur.level().isClientSide) return;
        Reste reste = RESTES.get(joueur.getUUID());
        if (reste == null) return;
        if (--reste.ticks % 5 == 0) {
            AccessoriesCapability porte = AccessoriesCapability.get(joueur);
            if (porte != null && joueur.isAlive()) {
                for (ItemStack attendu : reste.objets) {
                    for (ItemStack objet : joueur.getInventory().items) {
                        if (attendu.isEmpty()) break;
                        if (!objet.isEmpty() && ItemStack.isSameItemSameComponents(objet, attendu)) {
                            attendu.shrink(equiper(porte, objet, attendu.getCount()));
                        }
                    }
                }
            }
        }
        if (reste.ticks <= 0) RESTES.remove(joueur.getUUID());
    }

    static void depart(PlayerEvent.PlayerLoggedOutEvent event) {
        RESTES.remove(event.getEntity().getUUID());
    }

    /** Remplit les emplacements libres sans jamais remplacer ce qui est porté. Renvoie le nombre d'objets équipés. */
    private static int equiper(AccessoriesCapability porte, ItemStack objet, int maximum) {
        int equipes = 0;
        for (AccessoriesContainer emplacements : porte.getContainers().values()) {
            for (int i = 0; i < emplacements.getSize(); i++) {
                if (objet.isEmpty() || equipes >= maximum) return equipes;
                if (!emplacements.getAccessories().getItem(i).isEmpty()) continue;
                SlotReference place = emplacements.createReference(i);
                if (!AccessoriesAPI.canInsertIntoSlot(objet, place)) continue;
                int nombre = Math.min(maximum - equipes, Math.min(objet.getCount(),
                        Math.max(1, AccessoriesAPI.getOrDefaultAccessory(objet).maxStackSize(objet))));
                if (place.setStack(objet.copyWithCount(nombre))) {
                    objet.shrink(nombre);
                    equipes += nombre;
                }
            }
        }
        return equipes;
    }
}
