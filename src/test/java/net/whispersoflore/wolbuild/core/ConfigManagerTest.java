package net.whispersoflore.wolbuild.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigManagerTest {

    @Test
    void loadUsesSafeDefaultsWhenCoreSectionIsAbsent() {
        FakePluginContext ctx = new FakePluginContext();
        ConfigManager manager = new ConfigManager(ctx);

        manager.load();

        assertEquals(CoreConfig.defaults(), manager.core());
        assertEquals(1, ctx.saveDefaultConfigCalls);
    }

    @Test
    void loadReadsExplicitValues() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("core.debug", true);
        ctx.config.set("core.language", "fr_FR");
        ConfigManager manager = new ConfigManager(ctx);

        manager.load();

        assertTrue(manager.core().debug());
        assertEquals("fr_FR", manager.core().language());
    }

    @Test
    void loadRejectsWrongTypeForDebug() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("core.debug", "not-a-boolean");
        ConfigManager manager = new ConfigManager(ctx);

        assertThrows(ConfigValidationException.class, manager::load);
    }

    @Test
    void loadRejectsBlankLanguage() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("core.language", "   ");
        ConfigManager manager = new ConfigManager(ctx);

        assertThrows(ConfigValidationException.class, manager::load);
    }

    @Test
    void reloadReReadsConfigWithoutTouchingIntegrations() {
        FakePluginContext ctx = new FakePluginContext();
        ConfigManager manager = new ConfigManager(ctx);
        manager.load();

        ctx.config.set("core.debug", true);
        manager.reload();

        assertTrue(manager.core().debug());
        assertEquals(1, ctx.reloadConfigCalls);
        assertFalse(manager.core().language().isBlank());
    }

    @Test
    void loadUsesSafeDefaultsForDatabaseSectionWhenAbsent() {
        FakePluginContext ctx = new FakePluginContext();
        ConfigManager manager = new ConfigManager(ctx);

        manager.load();

        assertEquals(DatabaseConfig.defaults(), manager.database());
    }

    @Test
    void loadReadsExplicitDatabaseValues() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("database.type", "sqlite");
        ctx.config.set("database.file", "custom.db");
        ConfigManager manager = new ConfigManager(ctx);

        manager.load();

        assertEquals("sqlite", manager.database().type());
        assertEquals("custom.db", manager.database().file());
    }

    @Test
    void loadRejectsUnsupportedDatabaseType() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("database.type", "mysql");
        ConfigManager manager = new ConfigManager(ctx);

        assertThrows(ConfigValidationException.class, manager::load);
    }

    @Test
    void loadRejectsBlankDatabaseFile() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("database.file", "   ");
        ConfigManager manager = new ConfigManager(ctx);

        assertThrows(ConfigValidationException.class, manager::load);
    }
}
