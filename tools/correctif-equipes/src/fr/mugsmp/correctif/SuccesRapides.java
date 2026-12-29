package fr.mugsmp.correctif;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * Le pack a environ 24 000 succès invisibles qui ne servent qu'à débloquer une
 * recette. Quark débloque déjà toutes les recettes à la connexion, et son propre
 * filtre reste sans effet dans cette version. Résultat : chaque joueur en gardait
 * plus de 20 000 dans son fichier, et le serveur gelait 6 secondes à chaque
 * connexion pour les relire, car le jeu compare chaque ligne à toutes les autres.
 */
public final class SuccesRapides {
	private static final Logger JOURNAL = LogUtils.getLogger();
	private static final String CRITERE = "has_the_recipe";
	private static volatile Set<ResourceLocation> retires = Set.of();

	private SuccesRapides() {
	}

	/** Retire les succès qui ne font que débloquer une recette, sauf si un autre succès en dépend. */
	public static Map<ResourceLocation, JsonElement> sansRecettes(Map<ResourceLocation, JsonElement> succes) {
		Set<ResourceLocation> inutiles = new HashSet<>();
		succes.forEach((id, json) -> {
			if (neFaitQueDebloquer(id, json)) inutiles.add(id);
		});
		succes.forEach((id, json) -> {
			if (inutiles.contains(id)) return;
			ResourceLocation parent = parent(json);
			while (parent != null && inutiles.remove(parent)) parent = parent(succes.get(parent));
		});
		Map<ResourceLocation, JsonElement> gardes = new HashMap<>(succes);
		gardes.keySet().removeAll(inutiles);
		retires = Set.copyOf(inutiles);
		JOURNAL.info("MugSMP : {} succès de recettes ignorés, {} gardés", inutiles.size(), gardes.size());
		return gardes;
	}

	private static boolean neFaitQueDebloquer(ResourceLocation id, JsonElement json) {
		if (!id.getPath().startsWith("recipes/") && !id.getPath().startsWith("recipe/")) return false;
		if (!(json instanceof JsonObject objet) || objet.has("display")) return false;
		if (!(objet.get("criteria") instanceof JsonObject criteres) || !criteres.has(CRITERE)) return false;
		if (!objet.has("rewards")) return true;
		return objet.get("rewards") instanceof JsonObject gains && Set.of("recipes").containsAll(gains.keySet());
	}

	private static ResourceLocation parent(JsonElement json) {
		if (!(json instanceof JsonObject objet) || !objet.has("parent") || !objet.get("parent").isJsonPrimitive()) return null;
		return ResourceLocation.tryParse(objet.get("parent").getAsString());
	}

	/** Même lecture que le jeu, sans comparer chaque ligne à toutes les autres. */
	public static <K, V> Codec<Map<K, V>> lecture(UnboundedMapCodec<K, V> origine) {
		return Codec.of(origine, new Decoder<>() {
			@Override
			public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T donnees) {
				Map<K, V> lus = new LinkedHashMap<>();
				Optional<java.util.stream.Stream<Pair<T, T>>> lignes = ops.getMapValues(donnees).result();
				if (lignes.isEmpty()) return origine.decode(ops, donnees);
				for (Iterator<Pair<T, T>> i = lignes.get().iterator(); i.hasNext();) {
					Pair<T, T> ligne = i.next();
					Optional<K> cle = origine.keyCodec().parse(ops, ligne.getFirst()).result();
					// Succès retiré du jeu : le garder ne ferait que remplir le journal.
					if (cle.isPresent() && retires.contains(cle.get())) continue;
					Optional<V> valeur = origine.elementCodec().parse(ops, ligne.getSecond()).result();
					// Au moindre doute, le jeu relit tout à sa façon.
					if (cle.isEmpty() || valeur.isEmpty() || lus.putIfAbsent(cle.get(), valeur.get()) != null) {
						return origine.decode(ops, donnees);
					}
				}
				return DataResult.success(Pair.of(lus, donnees));
			}
		});
	}
}
