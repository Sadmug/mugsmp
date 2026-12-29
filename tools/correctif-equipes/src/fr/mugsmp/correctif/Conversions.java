package fr.mugsmp.correctif;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;

/**
 * Un seul minerai par métal. Les anciens blocs posés sur la carte et les anciens
 * objets rangés dans un inventaire ou un coffre deviennent ceux du mod gardé, au
 * moment où le jeu les relit. La liste est dans mugsmp_conversions.json. Si le mod
 * d'arrivée est absent, rien ne change : on ne perd jamais un bloc ni un objet.
 */
public final class Conversions {
	private static final Logger JOURNAL = LogUtils.getLogger();
	private static final Map<ResourceLocation, ResourceLocation> BLOCS = new HashMap<>();
	private static final Map<ResourceLocation, ResourceLocation> OBJETS = new HashMap<>();

	static {
		try (InputStream flux = Conversions.class.getResourceAsStream("/mugsmp_conversions.json")) {
			JsonObject liste = JsonParser.parseReader(new InputStreamReader(flux, StandardCharsets.UTF_8)).getAsJsonObject();
			remplir(liste.getAsJsonObject("blocs"), BLOCS);
			OBJETS.putAll(BLOCS); // un bloc rangé dans un coffre est un objet du même nom
			remplir(liste.getAsJsonObject("objets"), OBJETS);
		} catch (Exception e) {
			BLOCS.clear();
			OBJETS.clear();
			JOURNAL.error("MugSMP : liste des conversions illisible, aucun minerai ne sera converti", e);
		}
	}

	private Conversions() {
	}

	private static void remplir(JsonObject source, Map<ResourceLocation, ResourceLocation> liste) {
		source.entrySet().forEach(e -> liste.put(ResourceLocation.parse(e.getKey()), ResourceLocation.parse(e.getValue().getAsString())));
	}

	public static Codec<Block> blocs(Codec<Block> origine) {
		return origine.xmap(Conversions::bloc, Function.identity());
	}

	public static Codec<Holder<Item>> objets(Codec<Holder<Item>> origine) {
		return origine.xmap(Conversions::objet, Function.identity());
	}

	static Block bloc(Block ancien) {
		ResourceLocation nouveau = BLOCS.get(ancien.builtInRegistryHolder().key().location());
		return nouveau == null ? ancien : BuiltInRegistries.BLOCK.getOptional(nouveau).orElse(ancien);
	}

	static Holder<Item> objet(Holder<Item> ancien) {
		ResourceLocation nouveau = ancien.unwrapKey().map(cle -> OBJETS.get(cle.location())).orElse(null);
		if (nouveau == null) return ancien;
		return BuiltInRegistries.ITEM.getHolder(nouveau).<Holder<Item>>map(h -> h).orElse(ancien);
	}
}
