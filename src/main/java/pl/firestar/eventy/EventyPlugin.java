package pl.firestar.eventy;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class EventyPlugin extends JavaPlugin {

    private EventManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        manager = new EventManager(this);
        manager.load();

        getServer().getPluginManager().registerEvents(new GuiListener(), this);

        EventyCommand cmd = new EventyCommand(this);
        getCommand("eventy").setExecutor(cmd);
        getCommand("eventy").setTabCompleter(cmd);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new EventyExpansion(this).register();
            getLogger().info("Zarejestrowano placeholdery %eventy_...%");
        }

        // co sekunde: sprawdz start eventu + odswiez otwarte GUI
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            manager.tick();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getOpenInventory().getTopInventory().getHolder() instanceof EventyGui gui) {
                    gui.refresh();
                }
            }
        }, 20L, 20L);
    }

    public EventManager manager() {
        return manager;
    }
}
