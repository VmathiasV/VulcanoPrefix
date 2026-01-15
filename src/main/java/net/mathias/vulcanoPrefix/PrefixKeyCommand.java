package net.mathias.vulcanoPrefix;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class PrefixKeyCommand implements CommandExecutor, TabCompleter {

    private final VulcanoPrefixPlugin pl;

    public PrefixKeyCommand(VulcanoPrefixPlugin pl) {
        this.pl = pl;
    }

    private boolean perm(CommandSender s) {
        return s.isOp() || s.hasPermission("vulcanoprefix.key.admin");
    }

    private void msg(CommandSender s, String m) {
        s.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + m);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!perm(sender)) {
            msg(sender, "§cKeine Rechte.");
            return true;
        }

        if (args.length == 0) {
            msg(sender, "§7Usage: §e/prefixkey give <prefix> <spieler> <anzahl>");
            msg(sender, "§7       §e/prefixkey list");
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);

        if (sub.equals("list")) {
            msg(sender, "§6§lPrefix-Key Liste:");
            for (Prefix p : pl.getPrefixManager().getAll()) {
                String nice = ColorUtil.color(p.getName());
                msg(sender, "§8- §e" + p.getId() + " §8» §r" + nice + " §7(§e" + p.getPrice() + " Coins§7)");
            }
            return true;
        }

        if (!sub.equals("give")) {
            msg(sender, "§7Usage: §e/prefixkey give <prefix> <spieler> <anzahl>");
            msg(sender, "§7       §e/prefixkey list");
            return true;
        }

        if (args.length < 4) {
            msg(sender, "§7Usage: §e/prefixkey give <prefix> <spieler> <anzahl>");
            return true;
        }

        String prefixId = args[1];
        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            msg(sender, "§cSpieler nicht online.");
            return true;
        }

        Prefix prefix = pl.getPrefixManager().get(prefixId);
        if (prefix == null) {
            msg(sender, "§cUnbekannter Prefix: §f" + prefixId);
            return true;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[3]);
        } catch (NumberFormatException ex) {
            msg(sender, "§cAnzahl muss eine Zahl sein.");
            return true;
        }
        amount = Math.max(1, amount);

        ItemStack key = PrefixKeyItem.create(pl, prefix, amount);

        var left = target.getInventory().addItem(key);
        left.values().forEach(it -> target.getWorld().dropItemNaturally(target.getLocation(), it));

        String niceName = ColorUtil.color(prefix.getName());

        msg(sender, "§aPrefix-Key gegeben: §r" + niceName
                + " §7x§e" + amount + " §7→ §f" + target.getName());

        msg(target, "§aDu hast §e" + amount + "§a Prefix-Key(s) erhalten: §r" + niceName);
        msg(target, "§7Rechtsklick, um den Prefix freizuschalten.");

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String alias, String[] a) {
        if (!perm(s)) return Collections.emptyList();

        List<String> out = new ArrayList<>();

        if (a.length == 1) {
            out.add("give");
            out.add("list");
            return filter(out, a[0]);
        }

        if (a.length == 2 && a[0].equalsIgnoreCase("give")) {
            for (Prefix p : pl.getPrefixManager().getAll()) out.add(p.getId());
            return filter(out, a[1]);
        }

        if (a.length == 3 && a[0].equalsIgnoreCase("give")) {
            for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
            return filter(out, a[2]);
        }

        if (a.length == 4 && a[0].equalsIgnoreCase("give")) {
            out.addAll(List.of("1", "2", "5", "10"));
            return filter(out, a[3]);
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> input, String prefix) {
        String low = prefix == null ? "" : prefix.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String s : input) {
            if (s.toLowerCase().startsWith(low)) out.add(s);
        }
        return out;
    }
}
