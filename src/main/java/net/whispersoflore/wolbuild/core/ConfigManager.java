package net.whispersoflore.wolbuild.core;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.Set;

/**
 * Loads, validates, and exposes typed configuration
 * (docs/CONFIGURATION.md). A fresh installation must work immediately with
 * safe defaults; a value that is present but the wrong type is a validation
 * failure rather than a silently-ignored default, so misconfiguration is
 * never masked.
 */
public final class ConfigManager {

    private static final Set<String> SUPPORTED_DATABASE_TYPES = Set.of("sqlite");

    private final PluginContext ctx;
    private volatile CoreConfig core = CoreConfig.defaults();
    private volatile DatabaseConfig database = DatabaseConfig.defaults();

    public ConfigManager(PluginContext ctx) {
        this.ctx = ctx;
    }

    public CoreConfig core() {
        return core;
    }

    public DatabaseConfig database() {
        return database;
    }

    /**
     * Loads config.yml from disk (copying the bundled default if absent)
     * and validates it. Throws {@link ConfigValidationException} on the
     * first invalid value found.
     */
    public void load() {
        ctx.saveDefaultConfig();
        core = readCoreConfig(ctx.getConfig());
        database = readDatabaseConfig(ctx.getConfig());
    }

    /**
     * Reloads config.yml. Per docs/CONFIGURATION.md, messages/module
     * settings/feature options are reloadable but external hooks and core
     * architecture are not -- database connections are explicitly listed as
     * not-always-reloadable, so this re-reads the typed value for
     * diagnostics but callers must not use it to reopen a live connection.
     */
    public void reload() {
        ctx.reloadConfig();
        core = readCoreConfig(ctx.getConfig());
        database = readDatabaseConfig(ctx.getConfig());
    }

    private static CoreConfig readCoreConfig(FileConfiguration config) {
        boolean debug = readBoolean(config, "core.debug", CoreConfig.defaults().debug());
        String language = readNonBlankString(config, "core.language", CoreConfig.DEFAULT_LANGUAGE);
        return new CoreConfig(debug, language);
    }

    private static DatabaseConfig readDatabaseConfig(FileConfiguration config) {
        String type = readNonBlankString(config, "database.type", DatabaseConfig.DEFAULT_TYPE);
        if (!SUPPORTED_DATABASE_TYPES.contains(type.toLowerCase())) {
            throw new ConfigValidationException(
                    "'database.type' must be one of " + SUPPORTED_DATABASE_TYPES + ", got '" + type + "'");
        }
        String file = readNonBlankString(config, "database.file", DatabaseConfig.DEFAULT_FILE);
        return new DatabaseConfig(type, file);
    }

    private static boolean readBoolean(FileConfiguration config, String path, boolean defaultValue) {
        if (!config.contains(path)) {
            return defaultValue;
        }
        if (!config.isBoolean(path)) {
            throw new ConfigValidationException("'" + path + "' must be a boolean (true/false)");
        }
        return config.getBoolean(path);
    }

    private static String readNonBlankString(FileConfiguration config, String path, String defaultValue) {
        if (!config.contains(path)) {
            return defaultValue;
        }
        if (!config.isString(path) || config.getString(path, "").isBlank()) {
            throw new ConfigValidationException("'" + path + "' must be a non-empty string");
        }
        return config.getString(path);
    }
}
