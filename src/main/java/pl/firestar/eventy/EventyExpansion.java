package pl.firestar.eventy;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Placeholdery:
 *   %eventy_next_name%        nazwa kolejnego eventu (ᴋᴀᴘɪᴛᴀʟɪᴋɪ + gradient)
 *   %eventy_next_name_plain%  nazwa bez formatowania
 *   %eventy_next_time%        godzina kolejnego eventu (HH:mm)
 *   %eventy_next_in%          za ile (np. 1h 10min 5s)
 *   %eventy_next_in_short%    za ile (np. 1h 10min)
 *   %eventy_next_in_seconds%  za ile w sekundach
 *   %eventy_<id>_time / _in / _in_short / _in_seconds / _name / _name_plain
 *       np. %eventy_keyall_in%, %eventy_losowe_zadanie_time%
 */
public final class EventyExpansion extends PlaceholderExpansion {

    private final EventyPlugin plugin;

    public EventyExpansion(EventyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override public String getIdentifier() { return "eventy"; }
    @Override public String getAuthor() { return "FIRESTAR"; }
    @Override public String getVersion() { return plugin.getPluginMeta().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        EventManager mgr = plugin.manager();
        List<EventManager.Occurrence> up = mgr.upcoming();
        if (up.isEmpty()) return "";

        String p = params.toLowerCase(Locale.ROOT);
        EventManager.Occurrence occ = null;
        String field = null;

        if (p.startsWith("next_")) {
            occ = up.get(0);
            field = p.substring(5);
        } else {
            for (Event e : mgr.events()) {
                if (p.startsWith(e.id() + "_")) {
                    for (EventManager.Occurrence o : up) {
                        if (o.event().id().equals(e.id())) { occ = o; break; }
                    }
                    field = p.substring(e.id().length() + 1);
                    break;
                }
            }
        }
        if (occ == null || field == null) return null;

        long s = occ.secondsLeft(ZonedDateTime.now(mgr.zone()));
        return switch (field) {
            case "name" -> Fmt.legacy(occ.event().display());
            case "name_plain" -> occ.event().name();
            case "time" -> occ.when().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
            case "in" -> Fmt.fullIn(s);
            case "in_short" -> Fmt.shortIn(s);
            case "in_seconds" -> String.valueOf(s);
            default -> null;
        };
    }
}
