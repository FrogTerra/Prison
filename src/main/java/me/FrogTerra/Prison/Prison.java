package me.FrogTerra.Prison;


import lombok.Getter;
import me.FrogTerra.Prison.listeners.PlayerListener;
import me.FrogTerra.Prison.player.PlayerManager;
import me.FrogTerra.Prison.utils.ConfigManager;
import me.FrogTerra.Prison.inventory.InventoryCache;
import me.FrogTerra.Prison.inventory.InventoryManager;
import me.FrogTerra.Prison.utils.MessageUtils;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class Prison extends JavaPlugin {

    @Getter private static Prison instance;

    @Getter private Economy economy = null;
    @Getter public PlayerManager playerManager;
    @Getter public ConfigManager configManager;
    @Getter private InventoryManager inventoryManager;
    @Getter private InventoryCache inventoryCache;


    @Override
    public void onEnable() {
        instance = this;

        try {
            if (!setupEconomy()) {
                getLogger().severe(String.format("[%s] - Disabled due to no Vault dependency found!", getDescription().getName()));
                getServer().getPluginManager().disablePlugin(this);
                return;
            }

            playerManager = new PlayerManager();
            configManager = new ConfigManager();

            this.inventoryCache = new InventoryCache();
            this.inventoryManager = new InventoryManager();

            getServer().getPluginManager().registerEvents(new PlayerListener(configManager.getPlayerCount()), this);

            this.getLogger().info("Prison has been enabled successfully!");
        } catch (Exception exception) {
            this.getLogger().log(Level.SEVERE, "Failed to enable Prison", exception);
            this.getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        try {
            // Save all player data
            if (this.playerManager != null) this.playerManager.saveAllPlayers();
            if (this.configManager != null) this.configManager.saveConfigurations();
            this.getLogger().info("Prison has been disabled successfully!");
        } catch (Exception exception) {
            this.getLogger().log(Level.SEVERE, "Error during plugin disable", exception);
        }
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    /**
     * Send a formatted message to console
     *
     * @param message the message to send
     */
    public void logInfo(String message) {
        this.getLogger().info(MessageUtils.stripColors(message));
    }

    /**
     * Send a formatted warning to console
     *
     * @param message the warning message to send
     */
    public void logWarning(String message) {
        this.getLogger().warning(MessageUtils.stripColors(message));
    }

    /**
     * Send a formatted error to console
     *
     * @param message the error message to send
     */
    public void logError(String message) {
        this.getLogger().severe(MessageUtils.stripColors(message));
    }

    /**
     * Send a formatted error to console with exception
     *
     * @param message   the error message to send
     * @param exception the exception that occurred
     */
    public void logError(String message, Throwable exception) {
        this.getLogger().log(Level.SEVERE, MessageUtils.stripColors(message), exception);
    }
}