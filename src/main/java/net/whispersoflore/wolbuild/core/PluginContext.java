package net.whispersoflore.wolbuild.core;

import org.bukkit.Server;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.logging.Logger;

/**
 * The minimal surface WOLBuild's bootstrap and core services need from the
 * Paper plugin instance. Isolating it behind an interface keeps lifecycle,
 * configuration, and integration logic unit-testable without a live server
 * or a real {@code JavaPlugin} -- the main plugin class implements this
 * directly since {@code JavaPlugin} already provides every method here.
 */
public interface PluginContext {

    String getName();

    String getVersion();

    Server getServer();

    Logger getLogger();

    File getDataFolder();

    FileConfiguration getConfig();

    void saveDefaultConfig();

    void reloadConfig();

    /**
     * Persists the live in-memory {@link #getConfig()} back to config.yml.
     * Needed starting the WorldEdit Tools phase: {@code WandService#updateSettings}
     * writes wand configuration changes made through the GUI/commands back
     * to disk instead of only holding them in memory until next reload.
     */
    void saveConfig();

    /**
     * Self as a {@link Plugin}. Needed starting Phase 5: Bukkit's
     * {@code PluginManager.registerEvents(Listener, Plugin)} requires a
     * concrete plugin owner reference for the GUI listener; nothing else in
     * the bootstrap chain has one.
     */
    Plugin asPlugin();
}
