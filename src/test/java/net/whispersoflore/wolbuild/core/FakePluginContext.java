package net.whispersoflore.wolbuild.core;

import org.bukkit.Server;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.logging.Logger;

/**
 * Test double for {@link PluginContext}. No live Paper server exists for
 * this API version, so lifecycle logic is verified against this fake
 * instead -- see WOLBuildBootstrapTest for the "does WOLBuild actually
 * start" check. {@code dataFolder} defaults to a fresh temp directory so
 * storage (Phase 2) has somewhere to put its database file without every
 * test needing to set one up.
 */
public final class FakePluginContext implements PluginContext {

    public String name = "WOLBuild";
    public String version = "0.1.0-test";
    public Server server;
    public Plugin plugin;
    public final Logger logger = Logger.getLogger("WOLBuild-Test");
    public File dataFolder = createTempDataFolder();
    public FileConfiguration config = new YamlConfiguration();
    public int saveDefaultConfigCalls = 0;
    public int reloadConfigCalls = 0;
    public int saveConfigCalls = 0;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getVersion() {
        return version;
    }

    @Override
    public Server getServer() {
        return server;
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    @Override
    public File getDataFolder() {
        return dataFolder;
    }

    @Override
    public FileConfiguration getConfig() {
        return config;
    }

    @Override
    public void saveDefaultConfig() {
        saveDefaultConfigCalls++;
    }

    @Override
    public void reloadConfig() {
        reloadConfigCalls++;
    }

    @Override
    public void saveConfig() {
        saveConfigCalls++;
    }

    @Override
    public Plugin asPlugin() {
        return plugin;
    }

    private static File createTempDataFolder() {
        try {
            return Files.createTempDirectory("wolbuild-test").toFile();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
