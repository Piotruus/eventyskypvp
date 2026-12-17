package pl.firestar.eventy;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class EventyCommand implements TabExecutor {

    private final EventyPlugin plugin;

    public EventyCommand(EventyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("eventy.admin")) {
                sender.sendMessage(Component.text("Brak uprawnien.", NamedTextColor.RED));
                return true;
            }
            plugin.reloadConfig();
            plugin.manager().load();
            sender.sendMessage(Component.text("Przeladowano config.", NamedTextColor.GREEN));
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("start")) {
            if (!sender.hasPermission("eventy.admin")) {
                sender.sendMessage(Component.text("Brak uprawnien.", NamedTextColor.RED));
                return true;
            }
            Event e = args.length > 1 ? plugin.manager().event(args[1]) : null;
            if (e == null) {
                sender.sendMessage(Component.text("Uzycie: /eventy start <id eventu>", NamedTextColor.RED));
                return true;
            }
            plugin.manager().start(e);
            return true;
        }

        if (!(sender instanceof Player p)) {
            sender.sendMessage("Ta komenda jest tylko dla graczy.");
            return true;
        }
        p.openInventory(new EventyGui(plugin.manager()).getInventory());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (!sender.hasPermission("eventy.admin")) return out;
        if (args.length == 1) {
            for (String s : List.of("reload", "start")) {
                if (s.startsWith(args[0].toLowerCase(Locale.ROOT))) out.add(s);
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("start")) {
            for (Event e : plugin.manager().events()) {
                if (e.id().startsWith(args[1].toLowerCase(Locale.ROOT))) out.add(e.id());
            }
        }
        return out;
    }
}
