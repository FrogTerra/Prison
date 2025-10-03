package me.FrogTerra.Prison.utils;

import lombok.Getter;
import me.FrogTerra.Prison.Prison;
import me.FrogTerra.Prison.listeners.PlayerListener;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public final class ConfigManager {
    private final Prison plugin;

    @Getter
    private FileConfiguration config;

    @Getter
    private FileConfiguration serverConfig;

    private File serverFile;

    public ConfigManager() {
        this.plugin = Prison.getInstance();


    }

    /**
     * Load all configuration files
     */
    private void loadConfigurations() {
        // Load main config
        this.plugin.saveDefaultConfig();
        this.config = this.plugin.getConfig();

        // Load server config
        this.serverFile = new File(this.plugin.getDataFolder(), "config.yml");
        if (!this.serverFile.exists()) {
            try {
                this.serverFile.createNewFile();
            } catch (final Exception exception) {
                exception.printStackTrace();
            }
        }
        this.serverConfig = YamlConfiguration.loadConfiguration(serverFile);
    }

    /**
     * Save all configuration files
     */
    public void saveConfigurations() {
        try {
            savePlayerCount();
            this.plugin.saveConfig();
            this.plugin.logInfo("Configuration files saved successfully");
            this.serverConfig.save(serverFile);
        } catch (final IOException exception) {
            this.plugin.logError("Failed to save configuration files", exception);
        }
    }

    public int getPlayerCount() {
        return this.config.getInt("Playercount");
    }

    private void savePlayerCount() {
        this.config.set("Playercount", PlayerListener.getPlayerCount());
    }
}
