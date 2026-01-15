package net.mathias.vulcanoPrefix;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.PrefixNode;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PrefixManager {

    private final VulcanoPrefixPlugin pl;
    private final Map<String, Prefix> prefixes = new LinkedHashMap<>();

    private final Map<UUID, String> lastApplied = new HashMap<>();

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final int CUSTOM_PRIORITY = 10000;

    public PrefixManager(VulcanoPrefixPlugin pl) {
        this.pl = pl;
        loadPrefixes();
    }

    private void loadPrefixes() {
        prefixes.clear();
        FileConfiguration cfg = pl.getConfig();
        ConfigurationSection sec = cfg.getConfigurationSection("prefixes");
        if (sec == null) return;

        for (String id : sec.getKeys(false)) {
            ConfigurationSection pSec = sec.getConfigurationSection(id);
            if (pSec == null) continue;

            String name = pSec.getString("name", id);
            String prefixStyle = pSec.getString("prefix", "");
            double price = pSec.getDouble("price", 0.0);
            String permission = pSec.getString("permission", null);

            prefixes.put(id, new Prefix(id, name, prefixStyle, price, permission));
        }
    }

    public Collection<Prefix> getAll() {
        return prefixes.values();
    }

    public Prefix get(String id) {
        return prefixes.get(id);
    }

    private String path(UUID uuid) {
        return "players." + uuid.toString();
    }

    public boolean hasBought(UUID uuid, String id) {
        List<String> list = pl.getDataConfig().getStringList(path(uuid) + ".owned");
        return list.contains(id);
    }

    public void addOwned(UUID uuid, String id) {
        String base = path(uuid);
        List<String> list = new ArrayList<>(pl.getDataConfig().getStringList(base + ".owned"));
        if (!list.contains(id)) list.add(id);

        pl.getDataConfig().set(base + ".owned", list);
        pl.saveData();
    }

    public String getActiveId(UUID uuid) {
        return pl.getDataConfig().getString(path(uuid) + ".active", null);
    }

    public void setActive(UUID uuid, String idOrNull) {
        pl.getDataConfig().set(path(uuid) + ".active", idOrNull);
        pl.saveData();
        syncLuckPermsPrefix(uuid, idOrNull);
    }

    public boolean isUnlocked(Player p, String id) {
        Prefix prefix = get(id);
        if (prefix == null) return false;

        String perm = prefix.getPermission();
        if (perm != null && !perm.isEmpty() && p.hasPermission(perm)) {
            return true;
        }

        return hasBought(p.getUniqueId(), id);
    }

    public String getFormattedPrefix(Player p) {
        UUID uuid = p.getUniqueId();
        String active = getActiveId(uuid);
        if (active == null) return "";

        Prefix pr = get(active);
        if (pr == null) return "";

        return ColorUtil.color(pr.getPrefix());
    }

    public void autoSyncOnline() {
        LuckPerms lp = pl.getLuckPerms();
        if (lp == null) return;

        for (Player p : Bukkit.getOnlinePlayers()) {
            UUID uuid = p.getUniqueId();
            String activeId = getActiveId(uuid);

            if (activeId == null) {
                lastApplied.remove(uuid);
                continue;
            }

            syncLuckPermsPrefix(uuid, activeId);
        }
    }

    private void syncLuckPermsPrefix(UUID uuid, String activeId) {
        LuckPerms lp = pl.getLuckPerms();
        if (lp == null) return;

        User user = lp.getUserManager().getUser(uuid);
        if (user == null) return;

        if (activeId == null) {
            user.data().clear(NodeType.PREFIX.predicate());
            lp.getUserManager().saveUser(user);
            lastApplied.remove(uuid);
            return;
        }

        Prefix stylePrefix = get(activeId);
        if (stylePrefix == null) return;

        String desired = buildStyledPrefixText(lp, user, uuid, stylePrefix);
        if (desired == null) return;

        String last = lastApplied.get(uuid);
        if (desired.equals(last)) return;

        user.data().clear(NodeType.PREFIX.predicate());

        PrefixNode node = PrefixNode.builder(desired, CUSTOM_PRIORITY).build();
        user.data().add(node);

        lp.getUserManager().saveUser(user);

        lastApplied.put(uuid, desired);
    }

    private String buildStyledPrefixText(LuckPerms lp, User user, UUID uuid, Prefix stylePrefix) {
        String style = stylePrefix.getPrefix();

        String plainLabel = resolveBaseLabel(lp, user, uuid);
        if (plainLabel == null || plainLabel.isEmpty()) return null;

        List<String> colors = extractHexColors(style);

        String result;
        if (colors.isEmpty()) {
            result = ColorUtil.color(style + plainLabel);
        } else {
            result = ColorUtil.color(applyGradientColors(colors, plainLabel));
        }

        return result;
    }

    private String resolveBaseLabel(LuckPerms lp, User user, UUID uuid) {
        try {
            String pg = user.getPrimaryGroup();
            Group g = lp.getGroupManager().getGroup(pg);
            if (g != null) {
                String groupPrefix = g.getCachedData().getMetaData().getPrefix();
                if (groupPrefix != null && !groupPrefix.isEmpty()) {
                    return ChatColor.stripColor(ColorUtil.color(groupPrefix));
                }
            }
        } catch (Throwable ignored) {}

        String basePrefix = user.getCachedData().getMetaData().getPrefix();
        if (basePrefix != null && !basePrefix.isEmpty()) {
            String plain = ChatColor.stripColor(ColorUtil.color(basePrefix));
            if (plain != null && !plain.isEmpty()) return plain;
        }

        Player bp = Bukkit.getPlayer(uuid);
        if (bp != null) {
            String dn = ChatColor.stripColor(bp.getDisplayName());
            if (dn != null) return dn;
        }

        return "";
    }

    private List<String> extractHexColors(String style) {
        List<String> list = new ArrayList<>();
        if (style == null) return list;

        Matcher m = HEX_PATTERN.matcher(style);
        while (m.find()) {
            list.add(m.group(1));
        }
        return list;
    }

    private String applyGradientColors(List<String> colors, String text) {
        StringBuilder sb = new StringBuilder();
        int len = text.length();
        int cLen = colors.size();

        if (len == 0) return "";

        for (int i = 0; i < len; i++) {
            char ch = text.charAt(i);
            int colorIndex;

            if (len == 1 || cLen == 1) {
                colorIndex = 0;
            } else {
                colorIndex = (int) Math.round((double) i * (cLen - 1) / (double) (len - 1));
            }

            String hex = colors.get(colorIndex);
            sb.append("&#").append(hex).append(ch);
        }
        return sb.toString();
    }
}
