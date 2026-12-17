package pl.firestar.eventy;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class EventManager {

    public record Slot(LocalTime time, Event event) {}

    public record Occurrence(Event event, ZonedDateTime when) {
        public long secondsLeft(ZonedDateTime now) {
            return Math.max(0, Duration.between(now, when).getSeconds());
        }
    }

    private final EventyPlugin plugin;
    private final Map<String, Event> events = new LinkedHashMap<>();
    private final List<Slot> slots = new ArrayList<>();
    private ZoneId zone = ZoneId.of("Europe/Warsaw");
    private String lastKey = "";

    public EventManager(EventyPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        FileConfiguration cfg = plugin.getConfig();
        events.clear();
        slots.clear();

        try {
            zone = ZoneId.of(cfg.getString("timezone", "Europe/Warsaw"));
        } catch (Exception ex) {
            plugin.getLogger().warning("Zla strefa czasowa, uzywam Europe/Warsaw");
            zone = ZoneId.of("Europe/Warsaw");
        }

        ConfigurationSection es = cfg.getConfigurationSection("events");
        if (es != null) {
            for (String key : es.getKeys(false)) {
                ConfigurationSection s = es.getConfigurationSection(key);
                if (s == null) continue;
                List<String> g = s.getStringList("gradient");
                String c1 = g.size() > 0 ? g.get(0) : "#ffffff";
                String c2 = g.size() > 1 ? g.get(1) : c1;
                String id = key.toLowerCase(Locale.ROOT);
                events.put(id, new Event(id, s.getString("name", key), c1, c2, s.getStringList("commands")));
            }
        }

        ConfigurationSection sc = cfg.getConfigurationSection("schedule");
        if (sc != null) {
            for (String t : sc.getKeys(false)) {
                String id = String.valueOf(sc.getString(t)).toLowerCase(Locale.ROOT);
                Event e = events.get(id);
                if (e == null) {
                    plugin.getLogger().warning("Harmonogram " + t + ": nieznany event '" + id + "'");
                    continue;
                }
                try {
                    String fixed = (t.length() == 4 && t.charAt(1) == ':') ? "0" + t : t;
                    slots.add(new Slot(LocalTime.parse(fixed), e));
                } catch (DateTimeParseException ex) {
                    plugin.getLogger().warning("Zla godzina w harmonogramie: " + t);
                }
            }
        }
        slots.sort(Comparator.comparing(Slot::time));
    }

    public ZoneId zone() {
        return zone;
    }

    public Collection<Event> events() {
        return events.values();
    }

    public Event event(String id) {
        return events.get(id.toLowerCase(Locale.ROOT));
    }

    /** Najblizsze wystapienie kazdego wpisu z harmonogramu (w ciagu 24h), posortowane. */
    public List<Occurrence> upcoming() {
        ZonedDateTime now = ZonedDateTime.now(zone);
        List<Occurrence> out = new ArrayList<>();
        for (Slot s : slots) {
            ZonedDateTime when = now.with(s.time());
            if (!when.isAfter(now)) when = when.plusDays(1);
            out.add(new Occurrence(s.event(), when));
        }
        out.sort(Comparator.comparing(Occurrence::when));
        return out;
    }

    /** Wywolywane co sekunde (watek glowny). */
    public void tick() {
        ZonedDateTime now = ZonedDateTime.now(zone);
        LocalTime cur = now.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
        for (Slot s : slots) {
            if (!s.time().equals(cur)) continue;
            String key = now.toLocalDate() + " " + cur;
            if (key.equals(lastKey)) return;
            lastKey = key;
            start(s.event());
            return;
        }
    }

    /** Start eventu: title u wszystkich + wiadomosc na czacie + komendy z configu. */
    public void start(Event e) {
        FileConfiguration cfg = plugin.getConfig();
        Component ev = e.display();

        Component title = Fmt.MM.deserialize(cfg.getString("messages.title", "<event>"),
                Placeholder.component("event", ev));
        Component subtitle = Fmt.MM.deserialize(cfg.getString("messages.subtitle", ""),
                Placeholder.component("event", ev));
        Component chat = Fmt.MM.deserialize(cfg.getString("messages.chat", "<event>"),
                Placeholder.component("event", ev));

        Title t = Title.title(title, subtitle, Title.Times.times(
                Duration.ofMillis(500), Duration.ofSeconds(4), Duration.ofMillis(1000)));

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.showTitle(t);
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        }
        Bukkit.getServer().sendMessage(chat);

        for (String cmd : e.commands()) {
            if (cmd == null || cmd.isBlank()) continue;
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }
    }
}
