package fr.mugsmp.correctif.mixin.ae2;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixBlockEntity;
import fr.mugsmp.correctif.MatriceDepot;
import fr.mugsmp.correctif.MatriceDette;
import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * La super matrice d'assemblage ne gardait ses fabrications qu'en mémoire : un redémarrage, un chunk
 * déchargé, un bloc cassé ou le bouton Annuler effaçaient les objets. Ce qu'elle doit est désormais
 * confié à son bloc principal, qui l'enregistre, puis rendu quand elle se reforme.
 */
@Pseudo
@Mixin(targets = "com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixCluster", remap = false)
public abstract class MatriceMixin implements MatriceDette {
    @Shadow @Final private List<?> parts;
    @Shadow @Final private Map<?, ?> batchQueue;
    @Shadow @Final private List<?> fallbackThreads;
    @Shadow @Final private Object2LongLinkedOpenHashMap<AEKey> outputBuffer;
    @Shadow private SuperAssemblerMatrixBlockEntity core;
    @Shadow private boolean destroyed;
    @Unique private KeyCounter mugsmp$annule;

    @Override
    public KeyCounter mugsmp$dette() {
        KeyCounter total = new KeyCounter();
        if (destroyed) return total;
        for (Object o : batchQueue.values()) {
            MatriceTacheAccessor t = (MatriceTacheAccessor) o;
            total.add(t.mugsmp$objet(), t.mugsmp$parFabrication() * t.mugsmp$fabrications());
        }
        if (mugsmp$lotActif() instanceof MatriceLotAccessor lot) {
            total.add(lot.mugsmp$objet(), lot.mugsmp$parFabrication() * lot.mugsmp$fabrications());
        }
        for (Object o : fallbackThreads) {
            MatriceFilAccessor fil = (MatriceFilAccessor) o;
            if (core == null || core.getLevel() == null) continue;
            List<ItemStack> grille = new ArrayList<>(9);
            for (ItemStack s : fil.mugsmp$grille()) grille.add(s == null ? ItemStack.EMPTY : s.copy());
            CraftingInput entree = CraftingInput.of(3, 3, grille);
            mugsmp$ajouter(total, fil.mugsmp$modele().assemble(entree, core.getLevel()), fil.mugsmp$fabrications());
            for (ItemStack reste : fil.mugsmp$modele().getRemainingItems(entree)) {
                mugsmp$ajouter(total, reste, fil.mugsmp$fabrications());
            }
        }
        for (var e : outputBuffer.object2LongEntrySet()) total.add(e.getKey(), e.getLongValue());
        return total;
    }

    @Unique
    private static void mugsmp$ajouter(KeyCounter total, ItemStack objet, long fois) {
        GenericStack g = GenericStack.fromItemStack(objet);
        if (g != null) total.add(g.what(), g.amount() * fois);
    }

    /** La matrice vient de se former : elle reprend ce que ses blocs avaient gardé. */
    @Inject(method = "done()V", at = @At("TAIL"))
    private void mugsmp$reprendre(CallbackInfo ci) {
        if (core == null || core.getLevel() == null || core.getLevel().isClientSide) return;
        boolean repris = false;
        for (Object o : parts) {
            if (!(o instanceof MatriceDepot d) || d.mugsmp$depot().isEmpty()) continue;
            for (var e : d.mugsmp$depot()) outputBuffer.addTo(e.getKey(), e.getLongValue());
            d.mugsmp$depot().clear();
            ((SuperAssemblerMatrixBlockEntity) o).saveChanges();
            repris = true;
        }
        if (repris) {
            core.saveChanges();
            core.wakeCoreNode();
        }
    }

    /** La matrice se défait : son bloc principal garde la dette. */
    @Inject(method = "destroy(Z)V", at = @At("HEAD"))
    private void mugsmp$confier(boolean silencieux, CallbackInfo ci) {
        if (destroyed || !(core instanceof MatriceDepot d)) return;
        KeyCounter dette = mugsmp$dette();
        batchQueue.clear();
        fallbackThreads.clear();
        outputBuffer.clear();
        if (dette.isEmpty()) return;
        // Le bloc principal vient d'être cassé (son chunk est chargé, mais il n'y est plus) : un autre garde la dette.
        // S'il est seulement déchargé, sa dette est déjà enregistrée avec lui.
        SuperAssemblerMatrixBlockEntity gardien = core;
        if (mugsmp$casse(core)) {
            for (Object o : parts) {
                if (o instanceof SuperAssemblerMatrixBlockEntity autre && o instanceof MatriceDepot && autre != core
                        && autre.getLevel() != null && autre.getLevel().isLoaded(autre.getBlockPos()) && !mugsmp$casse(autre)) {
                    gardien = autre;
                    d = (MatriceDepot) o;
                    break;
                }
            }
        }
        d.mugsmp$depot().addAll(dette);
        gardien.saveChanges();
    }

    @Unique
    private static boolean mugsmp$casse(SuperAssemblerMatrixBlockEntity bloc) {
        return bloc.getLevel() != null && bloc.getLevel().isLoaded(bloc.getBlockPos())
                && !bloc.getLevel().getBlockState(bloc.getBlockPos()).is(bloc.getBlockState().getBlock());
    }

    /** Le lot en cours est d'un type privé : la lecture se fait depuis la classe elle-même. */
    @Unique
    private Object mugsmp$lotActif() {
        try {
            var champ = Class.forName("com.extendedae_plus.content.matrix.supermatrix.SuperAssemblerMatrixCluster").getDeclaredField("activeBatch");
            champ.setAccessible(true);
            return champ.get(this);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Annuler rend les objets au lieu de les effacer. */
    @Inject(method = "cancelWork()V", at = @At("HEAD"))
    private void mugsmp$avantAnnulation(CallbackInfo ci) {
        mugsmp$annule = destroyed ? null : mugsmp$dette();
    }

    @Inject(method = "cancelWork()V", at = @At("TAIL"))
    private void mugsmp$apresAnnulation(CallbackInfo ci) {
        if (mugsmp$annule == null || core == null) return;
        for (var e : mugsmp$annule) outputBuffer.addTo(e.getKey(), e.getLongValue());
        mugsmp$annule = null;
        core.saveChanges();
        core.wakeCoreNode();
    }

    /** Le chunk doit être enregistré avec la dette du moment. */
    @Inject(method = "pushPattern(Lappeng/api/crafting/IPatternDetails;[Lappeng/api/stacks/KeyCounter;)Z", at = @At("RETURN"))
    private void mugsmp$enregistrer(IPatternDetails modele, KeyCounter[] entrees, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && core != null) core.saveChanges();
    }

    @Inject(method = "tick(I)Z", at = @At("RETURN"))
    private void mugsmp$enregistrerAvancee(int ticks, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && core != null) core.saveChanges();
    }
}
