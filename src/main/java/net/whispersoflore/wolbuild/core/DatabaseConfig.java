package net.whispersoflore.wolbuild.core;

/**
 * Typed view of the {@code database:} section of config.yml
 * (docs/CONFIGURATION.md "Database Settings", ADR-008: "configuration
 * selects provider and credentials"). SQLite is the only implemented
 * provider in Phase 2 (docs/ARCHITECTURE_REVIEW.md "Storage
 * recommendation"); MySQL/PostgreSQL remain named future options that
 * {@link ConfigManager} rejects until a provider actually exists for them.
 */
public record DatabaseConfig(String type, String file) {

    public static final String DEFAULT_TYPE = "sqlite";
    public static final String DEFAULT_FILE = "wolbuild.db";

    public static DatabaseConfig defaults() {
        return new DatabaseConfig(DEFAULT_TYPE, DEFAULT_FILE);
    }
}
