package net.mathias.vulcanoPrefix;

import net.luckperms.api.LuckPerms;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public class VulcanoPrefixPlugin extends JavaPlugin {

    public static final String SYSTEM_PREFIX = "§7[§6§lVulcano§f§lSMP§7] ";

    private static VulcanoPrefixPlugin instance;
    private Economy economy;
    private LuckPerms luckPerms;
    private File dataFile;
    private FileConfiguration dataConfig;
    private PrefixManager prefixManager;

    private NamespacedKey guiKey;

    private NamespacedKey keyItemKey;

    public static VulcanoPrefixPlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        setupDataFile();

        if (!setupEconomy()) {
            getLogger().severe("Vault Economy not found, disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        setupLuckPerms();

        guiKey = new NamespacedKey(this, "vp_gui_tag");


        keyItemKey = new NamespacedKey(this, "vp_prefix_key");

        prefixManager = new PrefixManager(this);

        PrefixCommand prefixCmd = new PrefixCommand(this);
        if (getCommand("prefix") != null) {
            getCommand("prefix").setExecutor(prefixCmd);
            getCommand("prefix").setTabCompleter(prefixCmd);
        }

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        getLogger().info("VulcanoPrefix enabled.");
    }

    @Override
    public void onDisable() {
        saveData();
        getLogger().info("VulcanoPrefix disabled.");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        economy = rsp.getProvider();
        return economy != null;
    }

    private void setupLuckPerms() {
        RegisteredServiceProvider<LuckPerms> provider = getServer().getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            luckPerms = provider.getProvider();
            getLogger().info("LuckPerms API found.");
        } else {
            getLogger().warning("LuckPerms API not found, using chat fallback.");
        }
    }

    private void setupDataFile() {
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                if (!getDataFolder().exists()) {
                    getDataFolder().mkdirs();
                }
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void saveData() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public FileConfiguration getDataConfig() {
        return dataConfig;
    }

    public PrefixManager getPrefixManager() {
        return prefixManager;
    }

    public Economy getEconomy() {
        return economy;
    }

    public NamespacedKey getGuiKey() {
        return guiKey;
    }

    public NamespacedKey getKeyItemKey() {
        return keyItemKey;
    }

    public LuckPerms getLuckPerms() {
        return luckPerms;
    }
}
