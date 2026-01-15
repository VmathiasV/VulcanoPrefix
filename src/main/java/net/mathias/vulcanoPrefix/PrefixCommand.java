package net.mathias.vulcanoPrefix;

import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class PrefixCommand implements CommandExecutor, TabCompleter {

    private final VulcanoPrefixPlugin pl;

    public PrefixCommand(VulcanoPrefixPlugin pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§cNur Spieler.");
            return true;
        }

        if (!p.hasPermission("vulcanoprefix.use")) {
            p.sendMessage(VulcanoPrefixPlugin.SYSTEM_PREFIX + "§cDu hast keine Rechte dafür.");
            return true;
        }

        PrefixGui.open(pl, p);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        return Collections.emptyList();
    }
}
