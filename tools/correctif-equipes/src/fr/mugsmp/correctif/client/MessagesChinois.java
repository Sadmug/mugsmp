package fr.mugsmp.correctif.client;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** ExtendedAE Plus écrit quelques messages en chinois dans son code, sans passer par ses fichiers de langue. */
public final class MessagesChinois {
    private static final Pattern MODELES = Pattern.compile("^(?:\\[EAP] )?\u6837\u677f\u7f29\u653e\\((\\S+) x(\\d+)\\): \u5171(\\d+), \u6210\u529f(\\d+), \u5931\u8d25(\\d+)$");
    private static final String MULTIPLIE = "\u500d\u589e";
    private static final String COPIE = "\u5df2\u590d\u5236\u65b9\u5757/\u90e8\u4ef6\u540d: ";
    private static final String COPIE_RATEE = "\u590d\u5236\u5931\u8d25";
    private static final String DIRECTION = "\u65b9\u5411: ";

    private MessagesChinois() {}

    public static void message(ClientChatReceivedEvent.System event) {
        String texte = event.getMessage().getString();
        Matcher modeles = MODELES.matcher(texte);
        if (modeles.matches()) {
            event.setMessage(Component.literal((modeles.group(1).equals(MULTIPLIE) ? "Mod\u00e8les multipli\u00e9s par " : "Mod\u00e8les divis\u00e9s par ")
                + modeles.group(2) + " : " + modeles.group(4) + " sur " + modeles.group(3)
                + (modeles.group(5).equals("0") ? "" : ", " + modeles.group(5) + " impossibles")));
        } else if (texte.startsWith(COPIE)) {
            event.setMessage(Component.literal("Nom copi\u00e9 : " + texte.substring(COPIE.length())));
        } else if (texte.startsWith(COPIE_RATEE)) {
            event.setMessage(Component.literal("Le nom n'a pas pu \u00eatre copi\u00e9"));
        }
    }

    public static void infobulle(ItemTooltipEvent event) {
        List<Component> lignes = event.getToolTip();
        for (int i = 0; i < lignes.size(); i++) {
            String texte = lignes.get(i).getString();
            if (texte.startsWith(DIRECTION)) lignes.set(i, Component.literal("C\u00f4t\u00e9 : " + texte.substring(DIRECTION.length())).withStyle(lignes.get(i).getStyle()));
        }
    }
}
