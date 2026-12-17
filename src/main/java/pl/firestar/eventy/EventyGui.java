package pl.firestar.eventy;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class EventyGui implements InventoryHolder {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");
    private static final TextColor HOUR_COLOR = TextColor.fromHexString("#ffaa00");

    private final EventManager manager;
    private final Inventory inv;

    public EventyGui(EventManager manager) {
        this.manager = manager;
        this.inv = Bukkit.createInventory(this, 27, Fmt.gradient("Eventy serwerowe", "#ff9900", "#ffdd33"));
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, pane(paneFor(i)));
        }
        refresh();
    }

    @Override
    public Inventory getInventory() {
        return inv;
    }

    private static Material paneFor(int slot) {
        return switch (slot) {
            case 0, 8, 18, 26 -> Material.YELLOW_STAINED_GLASS_PANE;
            case 1, 7, 9, 17, 19, 25 -> Material.ORANGE_STAINED_GLASS_PANE;
            case 4, 10, 11, 12, 14, 15, 16, 22 -> Material.GRAY_STAINED_GLASS_PANE;
            default -> Material.LIGHT_GRAY_STAINED_GLASS_PANE;
        };
    }

    private static ItemStack pane(Material m) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(Component.text(" "));
        it.setItemMeta(meta);
        return it;
    }

    /** Odswiezanie tort (lore z odliczaniem) - wolane co sekunde dla otwartych GUI. */
    public void refresh() {
        ZonedDateTime now = ZonedDateTime.now(manager.zone());

        ItemStack cake = new ItemStack(Material.CAKE);
        ItemMeta meta = cake.getItemMeta();
        meta.displayName(Fmt.gradient("Eventy na trybie", "#ff9900", "#ffdd33")
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        for (EventManager.Occurrence o : manager.upcoming()) {
            long left = o.secondsLeft(now);
            Component line = Component.text("▪ ", NamedTextColor.DARK_GRAY)
                    .append(Component.text(o.when().format(HH_MM), HOUR_COLOR))
                    .append(Component.text(" → ", NamedTextColor.GRAY))
                    .append(o.event().display())
                    .append(Component.text(" (", NamedTextColor.GRAY))
                    .append(Component.text(Fmt.smallCaps("za") + " ", NamedTextColor.GRAY))
                    .append(Component.text(Fmt.shortIn(left), NamedTextColor.GREEN))
                    .append(Component.text(")", NamedTextColor.GRAY));
            lore.add(line.decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(lore);
        cake.setItemMeta(meta);
        inv.setItem(13, cake);
    }
}
