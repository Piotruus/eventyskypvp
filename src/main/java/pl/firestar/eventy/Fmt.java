package pl.firestar.eventy;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Locale;

public final class Fmt {

    public static final MiniMessage MM = MiniMessage.miniMessage();

    private static final String SC = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀsᴛᴜᴠᴡxʏᴢ";

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('§')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private Fmt() {}

    private static char base(char c) {
        return switch (c) {
            case 'ą' -> 'a';
            case 'ć' -> 'c';
            case 'ę' -> 'e';
            case 'ł' -> 'l';
            case 'ń' -> 'n';
            case 'ó' -> 'o';
            case 'ś' -> 's';
            case 'ź', 'ż' -> 'z';
            default -> c;
        };
    }

    public static String smallCaps(String in) {
        StringBuilder sb = new StringBuilder();
        for (char c : in.toLowerCase(Locale.ROOT).toCharArray()) {
            int i = base(c) - 'a';
            sb.append(i >= 0 && i < 26 ? SC.charAt(i) : c);
        }
        return sb.toString();
    }

    public static Component gradient(String text, String c1, String c2) {
        String s = "<bold><gradient:" + c1 + ":" + c2 + ">"
                + MM.escapeTags(smallCaps(text)) + "</gradient></bold>";
        return MM.deserialize(s);
    }

    /** Do PlaceholderAPI (kolory hex w formacie §x§r§r§g§g§b§b). */
    public static String legacy(Component c) {
        return LEGACY.serialize(c);
    }

    /** "1h 10min" / "40min" (zaokraglone w gore do pelnej minuty). */
    public static String shortIn(long seconds) {
        long mins = (seconds + 59) / 60;
        long h = mins / 60;
        long m = mins % 60;
        if (h > 0) return m > 0 ? h + "h " + m + "min" : h + "h";
        return m + "min";
    }

    /** "1h 10min 5s" (dokladnie, bez zer). */
    public static String fullIn(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        StringBuilder sb = new StringBuilder();
        if (h > 0) sb.append(h).append("h ");
        if (m > 0) sb.append(m).append("min ");
        if (s > 0 || sb.length() == 0) sb.append(s).append("s");
        return sb.toString().trim();
    }
}
