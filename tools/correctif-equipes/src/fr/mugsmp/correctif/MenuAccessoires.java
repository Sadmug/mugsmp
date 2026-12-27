package fr.mugsmp.correctif;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.slot.SlotGroup;
import io.wispforest.accessories.api.slot.SlotType;
import io.wispforest.accessories.data.SlotGroupLoader;
import io.wispforest.accessories.data.SlotTypeLoader;
import io.wispforest.accessories.menu.AccessoriesInternalSlot;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * L'inventaire de Minecraft avec les cases d'accessoires dans un panneau à gauche. Les 46 premières
 * cases sont celles de l'inventaire du joueur (fabrication, armure, sac, deuxième main).
 */
public final class MenuAccessoires extends AbstractContainerMenu {
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "mugsmp_correctif");
    public static final DeferredHolder<MenuType<?>, MenuType<MenuAccessoires>> TYPE = MENUS.register("accessoires",
            () -> IMenuTypeExtension.create((id, inventaire, tampon) ->
                    new MenuAccessoires(id, inventaire, tampon.readBoolean(), lire(tampon))));

    /** Les boutons. Les autres numéros sont ceux des cases à montrer ou cacher. */
    public static final int RETOUR = 0;
    public static final int APPARENCES = 1;
    private static final int SAC = 9;
    private static final int BARRE = 36;
    private static final int DEUXIEME_MAIN = 45;
    private static final int ACCESSOIRES = 46;
    private static final int LIGNES_MAX = 8;

    private record Place(String type, int rang) {}

    private final Player joueur;
    private final Map<String, Integer> tailles;
    private final int nombre;
    private final int colonnes;
    private boolean apparences;

    private MenuAccessoires(int id, Inventory inventaire, boolean apparences, List<Place> places) {
        super(TYPE.get(), id);
        this.apparences = apparences;
        joueur = inventaire.player;
        for (int i = 0; i < ACCESSOIRES; i++) addSlot(joueur.inventoryMenu.slots.get(i));
        nombre = places.size();
        colonnes = Math.max(Math.min(2, nombre), Math.ceilDiv(nombre, LIGNES_MAX));
        ajouter(places, false);
        ajouter(places, true);
        tailles = tailles(joueur);
        // Le serveur a déjà passé l'objet tenu à ce menu.
        if (joueur.level().isClientSide) joueur.inventoryMenu.setCarried(ItemStack.EMPTY);
    }

    private void ajouter(List<Place> places, boolean apparence) {
        AccessoriesCapability porte = AccessoriesCapability.get(joueur);
        for (int i = 0; i < places.size(); i++) {
            Place place = places.get(i);
            int x = 8 - largeur() + 18 * (i % colonnes);
            int y = 8 + 18 * (i / colonnes);
            AccessoriesContainer cases = porte == null ? null : porte.getContainers().get(place.type());
            addSlot(cases == null ? new CaseAbsente(x, y) : new Case(cases, apparence, place.rang(), x, y));
        }
    }

    /** Ouvre l'écran, avec l'objet que le joueur tenait au bout de la souris. */
    public static void ouvrir(ServerPlayer joueur, ItemStack tenu) {
        ouvrir(joueur, tenu, false);
    }

    private static void ouvrir(ServerPlayer joueur, ItemStack tenu, boolean apparences) {
        List<Place> places = places(joueur);
        joueur.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("container.crafting");
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventaire, Player proprietaire) {
                MenuAccessoires menu = new MenuAccessoires(id, inventaire, apparences, places);
                if (tenu != null) menu.setCarried(tenu);
                return menu;
            }

            @Override
            public boolean shouldTriggerClientSideContainerClosingOnOpen() {
                return false;
            }
        }, tampon -> {
            tampon.writeBoolean(apparences);
            tampon.writeVarInt(places.size());
            for (Place place : places) {
                tampon.writeUtf(place.type());
                tampon.writeVarInt(place.rang());
            }
        });
    }

    private static List<Place> lire(RegistryFriendlyByteBuf tampon) {
        int nombre = tampon.readVarInt();
        List<Place> places = new ArrayList<>();
        for (int i = 0; i < nombre; i++) places.add(new Place(tampon.readUtf(), tampon.readVarInt()));
        return places;
    }

    /** Les cases dans l'ordre d'Accessories, sans celles qu'aucun objet du pack ne peut remplir. */
    private static List<Place> places(Player joueur) {
        List<Place> places = new ArrayList<>();
        AccessoriesCapability porte = AccessoriesCapability.get(joueur);
        if (porte == null) return places;
        Collection<SlotType> utiles = porte.getHolder().showUnusedSlots() ? null
                : AccessoriesAPI.getUsedSlotsFor(joueur, joueur.getInventory());
        List<SlotGroup> groupes = new ArrayList<>(SlotGroupLoader.getGroups(joueur.level(), true));
        groupes.sort(Comparator.comparingInt(SlotGroup::order).reversed());
        for (SlotGroup groupe : groupes) {
            List<SlotType> types = new ArrayList<>();
            for (String nom : groupe.slots()) {
                SlotType type = SlotTypeLoader.getSlotType(joueur.level(), nom);
                if (type != null && (utiles == null || utiles.contains(type))) types.add(type);
            }
            types.sort(Comparator.comparingInt(SlotType::order).reversed());
            for (SlotType type : types) {
                AccessoriesContainer cases = porte.getContainers().get(type.name());
                if (cases == null) continue;
                for (int i = 0; i < cases.getSize(); i++) places.add(new Place(type.name(), i));
            }
        }
        return places;
    }

    private static Map<String, Integer> tailles(Player joueur) {
        Map<String, Integer> tailles = new HashMap<>();
        AccessoriesCapability porte = AccessoriesCapability.get(joueur);
        if (porte != null) porte.getContainers().forEach((nom, cases) -> tailles.put(nom, cases.getSize()));
        return tailles;
    }

    /** Un accessoire peut ouvrir ou fermer des cases : l'écran se refait aussitôt. */
    static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer joueur && joueur.containerMenu instanceof MenuAccessoires menu
                && !menu.tailles.equals(tailles(joueur))) {
            ouvrir(joueur, menu.lacher(), menu.apparences);
        }
    }

    private ItemStack lacher() {
        ItemStack tenu = getCarried();
        setCarried(ItemStack.EMPTY);
        return tenu;
    }

    public int nombre() {
        return nombre;
    }

    public int colonnes() {
        return colonnes;
    }

    public int lignes() {
        return nombre == 0 ? 0 : Math.ceilDiv(nombre, colonnes);
    }

    public int largeur() {
        return nombre == 0 ? 0 : 14 + 18 * colonnes;
    }

    public int hauteur() {
        return nombre == 0 ? 0 : 14 + 18 * lignes();
    }

    /** Vrai quand le panneau montre les apparences au lieu des accessoires. */
    public boolean apparences() {
        return apparences;
    }

    public void basculerApparences() {
        apparences = !apparences;
    }

    @Override
    public boolean clickMenuButton(Player proprietaire, int bouton) {
        if (bouton == RETOUR) {
            if (proprietaire instanceof ServerPlayer serveur) {
                ItemStack tenu = lacher();
                serveur.doCloseContainer();
                serveur.inventoryMenu.setCarried(tenu);
                serveur.inventoryMenu.sendAllDataToRemote();
            }
        } else if (bouton == APPARENCES) {
            basculerApparences();
        } else if (bouton > 0 && bouton < slots.size() && slots.get(bouton) instanceof Case choisie && !choisie.isCosmetic) {
            choisie.basculer();
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player proprietaire, int numero) {
        Slot depart = slots.get(numero);
        if (!depart.hasItem()) return ItemStack.EMPTY;
        ItemStack objet = depart.getItem();
        ItemStack avant = objet.copy();
        boolean equipe = false;
        if (numero == 0) {
            if (!moveItemStackTo(objet, SAC, DEUXIEME_MAIN, true)) return ItemStack.EMPTY;
            depart.onQuickCraft(objet, avant);
        } else if (numero < SAC || numero >= DEUXIEME_MAIN) {
            if (!moveItemStackTo(objet, SAC, DEUXIEME_MAIN, false)) return ItemStack.EMPTY;
        } else {
            EquipmentSlot place = proprietaire.getEquipmentSlotForItem(avant);
            int armure = 8 - place.getIndex();
            if (place.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !slots.get(armure).hasItem()) {
                equipe = moveItemStackTo(objet, armure, armure + 1, false);
            }
            int debut = apparences ? ACCESSOIRES + nombre : ACCESSOIRES;
            if (!equipe) equipe = moveItemStackTo(objet, debut, debut + nombre, false);
            if (!equipe && place == EquipmentSlot.OFFHAND && !slots.get(DEUXIEME_MAIN).hasItem()) {
                equipe = moveItemStackTo(objet, DEUXIEME_MAIN, DEUXIEME_MAIN + 1, false);
            }
            if (!equipe && !(numero < BARRE ? moveItemStackTo(objet, BARRE, DEUXIEME_MAIN, false)
                    : moveItemStackTo(objet, SAC, BARRE, false))) return ItemStack.EMPTY;
        }
        if (objet.isEmpty()) depart.setByPlayer(ItemStack.EMPTY, avant);
        else depart.setChanged();
        if (objet.getCount() == avant.getCount()) return ItemStack.EMPTY;
        depart.onTake(proprietaire, objet);
        if (numero == 0) proprietaire.drop(objet, false);
        // Le reste d'une pile dont un objet vient d'être équipé ne change pas de place.
        return equipe ? ItemStack.EMPTY : avant;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack objet, Slot place) {
        return !(place instanceof ResultSlot) && !(place instanceof Case) && super.canTakeItemForPickAll(objet, place);
    }

    @Override
    public void slotsChanged(Container contenu) {
        joueur.inventoryMenu.slotsChanged(contenu);
        super.slotsChanged(contenu);
    }

    @Override
    public void removed(Player proprietaire) {
        super.removed(proprietaire);
        proprietaire.inventoryMenu.removed(proprietaire);
    }

    @Override
    public boolean stillValid(Player proprietaire) {
        return true;
    }

    /**
     * Une case d'accessoire. Accessories remplace ses conteneurs quand leur taille change : on relit
     * toujours celui du moment, sinon un objet pourrait être pris deux fois.
     */
    public final class Case extends AccessoriesInternalSlot {
        private Case(AccessoriesContainer cases, boolean apparence, int rang, int x, int y) {
            super(cases, apparence, rang, x, y);
        }

        private AccessoriesContainer cases() {
            AccessoriesCapability porte = AccessoriesCapability.get(joueur);
            AccessoriesContainer cases = porte == null ? null : porte.getContainers().get(slotName());
            return cases != null && getContainerSlot() < cases.getSize() ? cases : null;
        }

        private Container objets() {
            AccessoriesContainer cases = cases();
            if (cases == null) return null;
            return isCosmetic ? cases.getCosmeticAccessories() : cases.getAccessories();
        }

        /** L'accessoire se voit-il sur le joueur ? */
        public boolean montre() {
            AccessoriesContainer cases = cases();
            return cases == null || cases.shouldRender(getContainerSlot());
        }

        private void basculer() {
            AccessoriesContainer cases = cases();
            if (cases == null || getContainerSlot() >= cases.renderOptions().size()) return;
            cases.renderOptions().set(getContainerSlot(), !cases.shouldRender(getContainerSlot()));
            cases.markChanged(false);
        }

        @Override
        public ItemStack getItem() {
            Container objets = objets();
            return objets == null ? ItemStack.EMPTY : objets.getItem(getContainerSlot());
        }

        @Override
        public void set(ItemStack objet) {
            Container objets = objets();
            if (objets == null) return;
            objets.setItem(getContainerSlot(), objet);
            objets.setChanged();
        }

        @Override
        public void setChanged() {
            Container objets = objets();
            if (objets != null) objets.setChanged();
        }

        @Override
        public ItemStack remove(int nombre) {
            Container objets = objets();
            return objets == null ? ItemStack.EMPTY : objets.removeItem(getContainerSlot(), nombre);
        }

        @Override
        public boolean mayPlace(ItemStack objet) {
            return cases() != null && super.mayPlace(objet);
        }

        @Override
        public boolean mayPickup(Player proprietaire) {
            return cases() != null && super.mayPickup(proprietaire);
        }

        @Override
        public boolean isActive() {
            return isCosmetic == apparences;
        }
    }

    /** Garde sa place dans la liste si le jeu du joueur ne connaît pas encore cette case. */
    private static final class CaseAbsente extends Slot {
        private CaseAbsente(int x, int y) {
            super(new SimpleContainer(1), 0, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack objet) {
            return false;
        }

        @Override
        public boolean isActive() {
            return false;
        }
    }
}
