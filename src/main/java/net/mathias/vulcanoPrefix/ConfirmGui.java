package net.mathias.vulcanoPrefix;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class ConfirmGui {

    public static class Holder implements InventoryHolder {
        private final String prefixId;

        public Holder(String prefixId) {
            this.prefixId = prefixId;
        }

        public String getPrefixId() {
            return prefixId;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public static void open(VulcanoPrefixPlugin pl, Player p, Prefix prefix) {
        String title = ColorUtil.color(pl.getConfig().getString("gui.confirm-title", "&8Prefix kaufen?"));
        Inventory inv = Bukkit.createInventory(new Holder(prefix.getId()), 9, title);

        ItemStack yes = new ItemStack(Material.GREEN_DYE);
        ItemMeta yMeta = yes.getItemMeta();
        yMeta.setDisplayName("§aBestätigen");

        PersistentDataContainer yPdc = yMeta.getPersistentDataContainer();
        yPdc.set(pl.getGuiKey(), PersistentDataType.STRING, "confirm:" + prefix.getId());

        yMeta.setLore(java.util.Arrays.asList(
                " ",
                "§7Rang-Farbe: " + ColorUtil.color(prefix.getPrefix() + "Spieler"),
                "§7Preis: §e" + prefix.getPrice() + " Coins",
                " ",
                "§aKlicke, um zu kaufen."
        ));
        yes.setItemMeta(yMeta);

        ItemStack no = new ItemStack(Material.RED_DYE);
        ItemMeta nMeta = no.getItemMeta();
        nMeta.setDisplayName("§cAbbrechen");

        PersistentDataContainer nPdc = nMeta.getPersistentDataContainer();
        nPdc.set(pl.getGuiKey(), PersistentDataType.STRING, "cancel");

        nMeta.setLore(java.util.Collections.singletonList("§7Klicke zum Abbrechen."));
        no.setItemMeta(nMeta);

        inv.setItem(3, yes);
        inv.setItem(5, no);

        p.openInventory(inv);
    }
}
