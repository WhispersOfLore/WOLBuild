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

    @Test
    void loadUsesSafeDefaultsForToolsSectionWhenAbsent() {
        FakePluginContext ctx = new FakePluginContext();
        ConfigManager manager = new ConfigManager(ctx);

        manager.load();

        assertEquals(ToolsConfig.defaults(), manager.tools());
    }

    @Test
    void loadReadsExplicitMaxOperationVolume() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("tools.max-operation-volume", 5000);
        ConfigManager manager = new ConfigManager(ctx);

        manager.load();

        assertEquals(5000L, manager.tools().maxOperationVolume());
    }

    @Test
    void loadRejectsNonPositiveMaxOperationVolume() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("tools.max-operation-volume", 0);
        ConfigManager manager = new ConfigManager(ctx);

        assertThrows(ConfigValidationException.class, manager::load);
    }

    @Test
    void loadUsesSafeDefaultsForWandSectionWhenAbsent() {
        FakePluginContext ctx = new FakePluginContext();
        ConfigManager manager = new ConfigManager(ctx);

        manager.load();

        assertEquals(net.whispersoflore.wolbuild.api.wand.WandSettings.defaults(), manager.wand());
    }

    @Test
    void loadRejectsInvalidWandMaterial() {
        FakePluginContext ctx = new FakePluginContext();
        ctx.config.set("wand.material", "not_a_real_material");
        ConfigManager manager = new ConfigManager(ctx);

        assertThrows(ConfigValidationException.class, manager::load);
    }

    @Test
    void updateWandPersistsAndSavesConfig() {
        FakePluginContext ctx = new FakePluginContext();
        ConfigManager manager = new ConfigManager(ctx);
        manager.load();

        net.whispersoflore.wolbuild.api.wand.WandSettings updated =
                new net.whispersoflore.wolbuild.api.wand.WandSettings("STICK", false, false);
        manager.updateWand(updated);

        assertEquals(updated, manager.wand());
        assertEquals(1, ctx.saveConfigCalls);
        assertEquals("STICK", ctx.config.getString("wand.material"));
    }
}
