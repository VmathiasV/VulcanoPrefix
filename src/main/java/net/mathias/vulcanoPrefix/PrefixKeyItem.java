package net.mathias.vulcanoPrefix;

import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.enchantments.Enchantment;

import java.util.ArrayList;
import java.util.List;

public class PrefixKeyItem {

    private PrefixKeyItem() {}

    public static ItemStack create(VulcanoPrefixPlugin pl, Prefix prefix, int amount) {
        ItemStack is = new ItemStack(Material.NAME_TAG, Math.max(1, amount));
        ItemMeta im = is.getItemMeta();
        if (im == null) return is;

        String niceName = ColorUtil.color(prefix.getName());

        im.setDisplayName("§6Prefix-Key §8» §r" + niceName);

        List<String> lore = new ArrayList<>();
        lore.add(" ");
        lore.add("§7Schaltet folgenden Prefix frei:");
        lore.add("§8• §r" + niceName);
        lore.add(" ");
        lore.add("§7Rechtsklick, um ihn");
        lore.add("§aeinzulösen§7.");
        lore.add(" ");
        lore.add("§8(ID: §7" + prefix.getId() + "§8)");
        im.setLore(lore);

        PersistentDataContainer pdc = im.getPersistentDataContainer();
        pdc.set(pl.getKeyItemKey(), PersistentDataType.STRING, "prefixkey:" + prefix.getId());

        im.addEnchant(Enchantment.UNBREAKING, 1, true);
        im.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        is.setItemMeta(im);
        return is;
    }

    public static String getPrefixId(VulcanoPrefixPlugin pl, ItemStack is) {
        if (is == null || !is.hasItemMeta()) return null;
        ItemMeta im = is.getItemMeta();
        if (im == null) return null;

        String tag = im.getPersistentDataContainer().get(pl.getKeyItemKey(), PersistentDataType.STRING);
        if (tag == null) return null;

        if (!tag.startsWith("prefixkey:")) return null;
        return tag.substring("prefixkey:".length());
    }

    public static boolean isKey(VulcanoPrefixPlugin pl, ItemStack is) {
        return getPrefixId(pl, is) != null;
    }
}
