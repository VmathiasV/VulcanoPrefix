package net.mathias.vulcanoPrefix;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Iterator;

public class PrefixGui {

    public static class Holder implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public static void open(VulcanoPrefixPlugin pl, Player p) {
        String title = ColorUtil.color(pl.getConfig().getString("gui.title", "&8Prefix-Auswahl"));
        int size = pl.getConfig().getInt("gui.size", 54);
        if (size <= 0 || size % 9 != 0) size = 54;

        Inventory inv = Bukkit.createInventory(new Holder(), size, title);

        ItemStack frame = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta fMeta = frame.getItemMeta();
        fMeta.setDisplayName(" ");
        frame.setItemMeta(fMeta);

        for (int i = 0; i < size; i++) {
            inv.setItem(i, frame.clone());
        }

        int[] slots = new int[] {
                10, 12, 14, 16,
                19, 21, 23, 25,
                28, 30, 32, 34,
                37, 39, 41, 43
        };

        Iterator<Prefix> it = pl.getPrefixManager().getAll().iterator();
        int index = 0;

        while (it.hasNext() && index < slots.length) {
            int slot = slots[index++];
            Prefix prefix = it.next();

            boolean unlocked = pl.getPrefixManager().isUnlocked(p, prefix.getId());
            boolean active = prefix.getId().equals(pl.getPrefixManager().getActiveId(p.getUniqueId()));

            ItemStack item = new ItemStack(Material.NAME_TAG);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ColorUtil.color(prefix.getName()));

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(pl.getGuiKey(), PersistentDataType.STRING, "prefix:" + prefix.getId());

            java.util.List<String> lore = new java.util.ArrayList<>();
            lore.add(" ");
            lore.add("§7Rang-Vorschau: " + ColorUtil.color(prefix.getPrefix() + "Spieler"));
            lore.add("§7Preis: §e" + prefix.getPrice() + " Coins");

            lore.add(" ");
            if (unlocked) {
                if (active) {
                    lore.add("§a✔ Ausgewählt");
                } else {
                    lore.add("§aFreigeschaltet - §7Klicke zum Auswählen");
                }
            } else {
                lore.add("§cNicht freigeschaltet");
                lore.add("§7Klicke zum Kaufen");
            }
            meta.setLore(lore);
            item.setItemMeta(meta);

            inv.setItem(slot, item);
        }

        int resetSlot = 49;
        if (resetSlot >= size) resetSlot = size - 1;

        ItemStack reset = new ItemStack(Material.BARRIER);
        ItemMeta rMeta = reset.getItemMeta();
        rMeta.setDisplayName("§cPrefix zurücksetzen");

        PersistentDataContainer rPdc = rMeta.getPersistentDataContainer();
        rPdc.set(pl.getGuiKey(), PersistentDataType.STRING, "prefix:reset");

        rMeta.setLore(java.util.Arrays.asList(
                " ",
                "§7Setzt deine Rangfarbe",
                "§7auf den Standard zurück."
        ));
        reset.setItemMeta(rMeta);
        inv.setItem(resetSlot, reset);

        p.openInventory(inv);
    }
}
