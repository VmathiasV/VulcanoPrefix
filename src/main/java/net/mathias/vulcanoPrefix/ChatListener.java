package net.mathias.vulcanoPrefix;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    private final VulcanoPrefixPlugin pl;

    public ChatListener(VulcanoPrefixPlugin pl) {
        this.pl = pl;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent e) {
        if (pl.getLuckPerms() != null) {
            return;
        }

        Player p = e.getPlayer();

        String customCodes = pl.getPrefixManager().getFormattedPrefix(p);
        if (customCodes == null || customCodes.isEmpty()) {
            return;
        }

        String oldFormat = e.getFormat();
        if (!oldFormat.contains("%1$s") || !oldFormat.contains("%2$s")) {
            oldFormat = "%1$s: %2$s";
        }

        e.setFormat(customCodes + oldFormat);
    }
}
