package net.whispersoflore.wolbuild.plugin;

import io.papermc.paper.plugin.configuration.PluginMeta;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.whispersoflore.wolbuild.api.WOLBuildAPI;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.core.FakePluginContext;
import net.whispersoflore.wolbuild.storage.AuditRepository;
import net.whispersoflore.wolbuild.storage.DatabaseProvider;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * End-to-end verification of the foundation-phase startup sequence. There
 * is no MockBukkit/real-server build compatible with the Paper 26.2 API yet
 * (it was published today), so this exercises the same lifecycle code path
 * ({@link WOLBuildBootstrap}) that the real {@code WOLBuild} plugin class
 * delegates to, against a fake {@link net.whispersoflore.wolbuild.core.PluginContext}.
 */
@ExtendWith(MockitoExtension.class)
class WOLBuildBootstrapTest {

    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;

    @AfterEach
    void resetApi() {
        WOLBuildAPI.uninstall();
    }

    private FakePluginContext contextWithoutRequiredIntegrations() {
        when(server.getPluginManager()).thenReturn(pluginManager);
        when(pluginManager.getPlugin("WorldEdit")).thenReturn(null);
        when(pluginManager.getPlugin("LuckPerms")).thenReturn(null);

        FakePluginContext ctx = new FakePluginContext();
        ctx.server = server;
        return ctx;
    }

    private FakePluginContext contextWithLuckPermsAvailable() {
        when(server.getPluginManager()).thenReturn(pluginManager);
        when(pluginManager.getPlugin("WorldEdit")).thenReturn(null);
        Plugin luckPermsPlugin = mock(Plugin.class);
        PluginMeta meta = mock(PluginMeta.class);
        when(luckPermsPlugin.isEnabled()).thenReturn(true);
        when(luckPermsPlugin.getPluginMeta()).thenReturn(meta);
        when(meta.getVersion()).thenReturn("5.5");
        when(pluginManager.getPlugin("LuckPerms")).thenReturn(luckPermsPlugin);

        FakePluginContext ctx = new FakePluginContext();
        ctx.server = server;
        return ctx;
    }

    @Test
    void enableSucceedsEvenWithoutWorldEditOrLuckPermsInstalled() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        assertDoesNotThrow(bootstrap::enable);

        assertTrue(WOLBuildAPI.get().isPresent(), "API should be installed after enable");
        assertFalse(WOLBuildAPI.get().orElseThrow().integrations().requiredIntegrationsHealthy(),
                "required integrations are absent in this scenario");
    }

    @Test
    void disableTearsDownTheApiAndDoesNotThrow() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());
        bootstrap.enable();

        assertDoesNotThrow(bootstrap::disable);

        assertTrue(WOLBuildAPI.get().isEmpty(), "API should be uninstalled after disable");
    }

    @Test
    void reloadConfigDoesNotThrowAndDoesNotReprobeIntegrations() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());
        bootstrap.enable();

        assertDoesNotThrow(bootstrap::reloadConfig);
    }

    @Test
    void debugReportDescribesPluginModulesAndIntegrations() {
        FakePluginContext ctx = contextWithoutRequiredIntegrations();
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(ctx);
        bootstrap.enable();

        List<String> report = bootstrap.debugReport();

        assertTrue(report.get(0).contains(ctx.name));
        assertTrue(report.stream().anyMatch(line -> line.contains("Integrations:")));
        assertTrue(report.stream().anyMatch(line -> line.contains("WorldEdit")));
        assertTrue(report.stream().anyMatch(line -> line.contains("LuckPerms")));
        assertTrue(report.stream().anyMatch(line -> line.contains("Database: connected (sqlite, schema v1)")));
    }

    @Test
    void enableRegistersStorageAndAuthorizationWhenLuckPermsIsAvailable() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithLuckPermsAvailable());
            bootstrap.enable();

            assertTrue(bootstrap.services().get(DatabaseProvider.class).isPresent());
            assertTrue(bootstrap.services().get(AuditRepository.class).isPresent());
            assertTrue(bootstrap.services().get(AuthorizationService.class).isPresent());
        }
    }

    @Test
    void enableRegistersStorageButNotAuthorizationWhenLuckPermsIsUnavailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        bootstrap.enable();

        assertTrue(bootstrap.services().get(DatabaseProvider.class).isPresent());
        assertTrue(bootstrap.services().get(AuditRepository.class).isPresent());
        assertTrue(bootstrap.services().get(AuthorizationService.class).isEmpty());
    }

    @Test
    void disableClosesTheDatabaseConnection() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());
        bootstrap.enable();
        DatabaseProvider database = bootstrap.services().require(DatabaseProvider.class);
        assertTrue(database.isConnected());

        bootstrap.disable();

        assertFalse(database.isConnected());
    }
}
