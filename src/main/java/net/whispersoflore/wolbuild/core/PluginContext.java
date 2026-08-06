package net.whispersoflore.wolbuild.core;

import org.bukkit.Server;
import org.bukkit.configuration.file.FileConfiguration;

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
}
