package net.mathias.vulcanoPrefix;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class GuiListener implements Listener {

    private final VulcanoPrefixPlugin pl;

    public GuiListener(VulcanoPrefixPlugin pl) {
        this.pl = pl;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;

        Inventory top = e.getView().getTopInventory();
        InventoryHolder holder = top.getHolder();

        if (!(holder instanceof PrefixGui.Holder) && !(holder instanceof ConfirmGui.Holder)) {
            return;
        }

        if (e.getRawSlot() < 0 || e.getRawSlot() >= top.getSize()) {
            return;
        }

        e.setCancelled(true);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        ItemMeta meta = clicked.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        String tag = pdc.get(pl.getGuiKey(), PersistentDataType.STRING);
        if (tag == null) return;

        if (holder instanceof PrefixGui.Holder) {

            if (tag.equals("prefix:reset")) {
                pl.getPrefixManager().setActive(p.getUniqueId(), null);
                p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§7Deine Rangfarbe wurde §azurückgesetzt§7.");
                p.closeInventory();
                return;
            }

            if (tag.startsWith("prefix:")) {
                String id = tag.substring("prefix:".length());
                Prefix prefix = pl.getPrefixManager().get(id);
                if (prefix == null) return;

                if (pl.getPrefixManager().isUnlocked(p, id)) {
                    pl.getPrefixManager().setActive(p.getUniqueId(), id);
                    p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§7Du verwendest jetzt diese Rangfarbe.");
                    p.closeInventory();
                    return;
                }

                if (consumeOneKey(p, id)) {
                    pl.getPrefixManager().addOwned(p.getUniqueId(), id);
                    pl.getPrefixManager().setActive(p.getUniqueId(), id);

                    p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§aPrefix-Key benutzt! §7Rangfarbe freigeschaltet & aktiviert.");
                    p.closeInventory();
                    return;
                }


                ConfirmGui.open(pl, p, prefix);
            }
            return;
        }

        if (holder instanceof ConfirmGui.Holder confirmHolder) {
            String id = confirmHolder.getPrefixId();
            Prefix prefix = pl.getPrefixManager().get(id);
            if (prefix == null) {
                p.closeInventory();
                return;
            }

            if (tag.startsWith("confirm:")) {
                if (pl.getPrefixManager().isUnlocked(p, id)) {
                    pl.getPrefixManager().setActive(p.getUniqueId(), id);
                    p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§7Diese Rangfarbe ist bereits freigeschaltet. §aAktiviert.");
                    p.closeInventory();
                    return;
                }

                Economy eco = pl.getEconomy();
                if (eco == null) {
                    p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§cKein Economy-Plugin verfügbar.");
                    p.closeInventory();
                    return;
                }

                double price = prefix.getPrice();
                double bal = eco.getBalance(p);

                if (bal < price) {
                    p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§cDu hast nicht genug Coins. (§e" + bal + "§c / §e" + price + "§c)");
                    p.closeInventory();
                    return;
                }

                eco.withdrawPlayer(p, price);
                pl.getPrefixManager().addOwned(p.getUniqueId(), id);
                pl.getPrefixManager().setActive(p.getUniqueId(), id);

                p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§aRangfarbe gekauft und aktiviert. §7(§e-" + price + " Coins§7)");
                p.closeInventory();
                return;
            }

            if (tag.equals("cancel")) {
                p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§7Kauf abgebrochen.");
                p.closeInventory();
            }
        }
    }



    private boolean consumeOneKey(Player p, String prefixId) {
        NamespacedKey k = pl.getKeyItemKey();

        ItemStack[] contents = p.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack it = contents[i];
            if (it == null || !it.hasItemMeta()) continue;

            String id = it.getItemMeta().getPersistentDataContainer().get(k, PersistentDataType.STRING);
            if (id == null || !id.equalsIgnoreCase(prefixId)) continue;

            int amt = it.getAmount();
            if (amt <= 1) {
                contents[i] = null;
            } else {
                it.setAmount(amt - 1);
                contents[i] = it;
            }

            p.getInventory().setContents(contents);
            p.updateInventory();
            return true;
        }

        return false;
    }
}
