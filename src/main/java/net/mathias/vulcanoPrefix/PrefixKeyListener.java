package net.mathias.vulcanoPrefix;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class PrefixKeyListener implements Listener {

    private final VulcanoPrefixPlugin pl;

    public PrefixKeyListener(VulcanoPrefixPlugin pl) {
        this.pl = pl;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onUse(PlayerInteractEvent e) {

        Action a = e.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK) return;

        EquipmentSlot hand = e.getHand();
        if (hand == null) return;

        Player p = e.getPlayer();


        ItemStack item = e.getItem();
        if (item == null) return;

        String prefixId = PrefixKeyItem.getPrefixId(pl, item);
        if (prefixId == null) return;


        e.setCancelled(true);

        Prefix prefix = pl.getPrefixManager().get(prefixId);
        if (prefix == null) {
            p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§cDieser Prefix-Key ist ungültig.");
            return;
        }

        if (pl.getPrefixManager().isUnlocked(p, prefixId)) {
            p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§7Dieser Prefix ist bereits freigeschaltet.");
            return;
        }


        pl.getPrefixManager().addOwned(p.getUniqueId(), prefixId);

        String niceName = ColorUtil.color(prefix.getName());
        p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§aPrefix freigeschaltet: §r" + niceName);
        p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§7Du kannst ihn jetzt mit §e/prefix §7auswählen.");


        consumeOne(p, hand);
    }

    private void consumeOne(Player p, EquipmentSlot hand) {
        ItemStack inHand = (hand == EquipmentSlot.OFF_HAND)
                ? p.getInventory().getItemInOffHand()
                : p.getInventory().getItemInMainHand();

        if (inHand == null) return;

        int amt = inHand.getAmount();
        if (amt <= 1) {
            if (hand == EquipmentSlot.OFF_HAND) {
                p.getInventory().setItemInOffHand(null);
            } else {
                p.getInventory().setItemInMainHand(null);
            }
        } else {
            inHand.setAmount(amt - 1);
            if (hand == EquipmentSlot.OFF_HAND) {
                p.getInventory().setItemInOffHand(inHand);
            } else {
                p.getInventory().setItemInMainHand(inHand);
            }
        }
    }
}
