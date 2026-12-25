package fr.mugsmp.correctif.mixin.fluidite;

import com.hrznstudio.emojiful.Constants;
import com.hrznstudio.emojiful.api.Emoji;
import com.hrznstudio.emojiful.render.EmojiFontHelper;
import fr.mugsmp.correctif.client.TriEmojis;
import java.util.HashMap;
import java.util.LinkedHashMap;
import net.minecraft.ChatFormatting;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** La liste du /give figeait le jeu : 2000 emojis essayés sur chaque nom d'objet. Voir TriEmojis. */
@Mixin(value = EmojiFontHelper.class, remap = false)
public abstract class EmojisMixin {
    @Inject(method = "getEmojiFormattedString", at = @At("HEAD"), cancellable = true)
    private static void mugsmp$sansEmoji(String texte, CallbackInfoReturnable<Pair<String, HashMap<Integer, Emoji>>> cir) {
        if (texte == null || texte.isEmpty()) return;
        try {
            if (!TriEmojis.possible(ChatFormatting.stripFormatting(texte), Constants.EMOJI_LIST)) {
                cir.setReturnValue(Pair.of(texte, new LinkedHashMap<>()));
            }
        } catch (RuntimeException listeEnChargement) {
            // Emojiful remplit sa liste dans un autre fil : on le laisse faire ce texte.
        }
    }
}
