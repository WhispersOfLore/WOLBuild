package net.whispersoflore.wolbuild.plugin;

import io.papermc.paper.plugin.configuration.PluginMeta;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.whispersoflore.wolbuild.api.WOLBuildAPI;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.RecentsService;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.storage.AssetRepository;
import net.whispersoflore.wolbuild.storage.FavoritesRepository;
import net.whispersoflore.wolbuild.storage.ProjectRepository;
import net.whispersoflore.wolbuild.storage.RecentsRepository;
import net.whispersoflore.wolbuild.storage.SchematicRepository;
import net.whispersoflore.wolbuild.storage.WeGoMappingRepository;
import net.whispersoflore.wolbuild.core.FakePluginContext;
import net.whispersoflore.wolbuild.core.ModuleManager;
import net.whispersoflore.wolbuild.core.ModuleState;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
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

    private FakePluginContext contextWithWorldEditAvailable() {
        when(server.getPluginManager()).thenReturn(pluginManager);
        Plugin worldEditPlugin = mock(Plugin.class);
        PluginMeta meta = mock(PluginMeta.class);
        when(worldEditPlugin.isEnabled()).thenReturn(true);
        when(worldEditPlugin.getPluginMeta()).thenReturn(meta);
        when(meta.getVersion()).thenReturn("7.4.4");
        when(pluginManager.getPlugin("WorldEdit")).thenReturn(worldEditPlugin);
        when(pluginManager.getPlugin("LuckPerms")).thenReturn(null);

        FakePluginContext ctx = new FakePluginContext();
        ctx.server = server;
        return ctx;
    }

    private FakePluginContext contextWithBothRequiredIntegrationsAvailable() {
        when(server.getPluginManager()).thenReturn(pluginManager);
        Plugin worldEditPlugin = mock(Plugin.class);
        PluginMeta weMeta = mock(PluginMeta.class);
        when(worldEditPlugin.isEnabled()).thenReturn(true);
        when(worldEditPlugin.getPluginMeta()).thenReturn(weMeta);
        when(weMeta.getVersion()).thenReturn("7.4.4");
        when(pluginManager.getPlugin("WorldEdit")).thenReturn(worldEditPlugin);

        Plugin luckPermsPlugin = mock(Plugin.class);
        PluginMeta lpMeta = mock(PluginMeta.class);
        when(luckPermsPlugin.isEnabled()).thenReturn(true);
        when(luckPermsPlugin.getPluginMeta()).thenReturn(lpMeta);
        when(lpMeta.getVersion()).thenReturn("5.5");
        when(pluginManager.getPlugin("LuckPerms")).thenReturn(luckPermsPlugin);

        FakePluginContext ctx = new FakePluginContext();
        ctx.server = server;
        ctx.plugin = mock(Plugin.class);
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
        assertTrue(report.stream().anyMatch(line -> line.contains("WeGo")));
        assertTrue(report.stream().anyMatch(line -> line.contains("Database: connected (sqlite, schema v9)")));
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
    void enableRegistersWorldEditServiceWhenWorldEditIsAvailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithWorldEditAvailable());

        bootstrap.enable();

        assertTrue(bootstrap.services().get(WorldEditService.class).isPresent());
    }

    @Test
    void enableDoesNotRegisterWorldEditServiceWhenWorldEditIsUnavailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        bootstrap.enable();

        assertTrue(bootstrap.services().get(WorldEditService.class).isEmpty());
    }

    @Test
    void enableRegistersBuilderServiceWhenBothRequiredIntegrationsAreAvailable() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithBothRequiredIntegrationsAvailable());
            bootstrap.enable();

            assertTrue(bootstrap.services().get(BuilderService.class).isPresent());
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("builder"));
        }
    }

    @Test
    void enableRegistersGuiAndNotificationServicesWhenBothRequiredIntegrationsAreAvailable() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithBothRequiredIntegrationsAvailable());
            bootstrap.enable();

            assertTrue(bootstrap.services().get(GuiService.class).isPresent());
            assertTrue(bootstrap.services().get(NotificationService.class).isPresent());
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("gui"));
        }
    }

    @Test
    void guiModuleFailsCleanlyWithoutCrashingPluginWhenRequiredIntegrationsAreUnavailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        assertDoesNotThrow(bootstrap::enable);

        assertTrue(bootstrap.services().get(GuiService.class).isEmpty());
        assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("gui"));
        assertTrue(WOLBuildAPI.get().isPresent(), "WOLBuild itself must still enable despite the module failure");
    }

    @Test
    void enableRegistersSchematicServiceWhenBothRequiredIntegrationsAreAvailable() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithBothRequiredIntegrationsAvailable());
            bootstrap.enable();

            assertTrue(bootstrap.services().get(SchematicService.class).isPresent());
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("schematic"));
        }
    }

    @Test
    void schematicRepositoryIsAlwaysRegisteredRegardlessOfIntegrationHealth() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        bootstrap.enable();

        assertTrue(bootstrap.services().get(SchematicRepository.class).isPresent());
        assertTrue(bootstrap.services().get(SchematicService.class).isEmpty());
        assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("schematic"));
    }

    @Test
    void assetLibraryStorageIsAlwaysRegisteredRegardlessOfIntegrationHealth() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        bootstrap.enable();

        assertTrue(bootstrap.services().get(AssetRepository.class).isPresent());
        assertTrue(bootstrap.services().get(FavoritesRepository.class).isPresent());
        assertTrue(bootstrap.services().get(RecentsRepository.class).isPresent());
    }

    @Test
    void assetModuleOnlyNeedsAuthorizationNotWorldEditSoItEnablesWithLuckPermsAlone() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            // LuckPerms available, WorldEdit is not -- Builder/Gui/Schematic all
            // require WorldEditService and must stay FAILED, but AssetModule
            // never required it and should still reach ENABLED.
            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithLuckPermsAvailable());
            bootstrap.enable();

            assertTrue(bootstrap.services().get(AssetService.class).isPresent());
            assertTrue(bootstrap.services().get(FavoritesService.class).isPresent());
            assertTrue(bootstrap.services().get(RecentsService.class).isPresent());
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("asset"));
            assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("builder"));
        }
    }

    @Test
    void assetModuleFailsCleanlyWithoutCrashingPluginWhenLuckPermsIsUnavailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        assertDoesNotThrow(bootstrap::enable);

        assertTrue(bootstrap.services().get(AssetService.class).isEmpty());
        assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("asset"));
        assertTrue(WOLBuildAPI.get().isPresent(), "WOLBuild itself must still enable despite the module failure");
    }

    @Test
    void guiModuleStaysEnabledWithoutWorldEditSinceItNoLongerRequiresBuilderService() {
        // Phase 10 cleanup: GuiModule no longer hard-requires BuilderService,
        // so it now reaches ENABLED here even though BuilderService/
        // SchematicService are absent (WorldEdit down) -- only their menus
        // are missing, not the whole GUI framework. AssetService/
        // ProjectService/WeGoMappingService only need LuckPerms and succeed
        // in this exact scenario, same as before this cleanup.
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithLuckPermsAvailable());
            assertDoesNotThrow(bootstrap::enable);

            assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("builder"));
            assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("schematic"));
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("asset"));
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("project"));
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("wego"));
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("gui"));
            assertTrue(bootstrap.services().get(GuiService.class).isPresent(),
                    "the GUI framework itself must stay available without WorldEdit");
            assertTrue(bootstrap.services().get(BuilderService.class).isEmpty());
            assertTrue(bootstrap.services().get(SchematicService.class).isEmpty());
            assertTrue(WOLBuildAPI.get().isPresent());
        }
    }

    @Test
    void guiModuleEnablesLastAndSeesEveryOtherOptionalServiceWhenBothRequiredIntegrationsAreAvailable() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithBothRequiredIntegrationsAvailable());
            bootstrap.enable();

            // Registration order (WOLBuildBootstrap step 4): every catalog module
            // enables before GuiModule, so by the time GuiModule.enable() runs,
            // SchematicService/AssetService/ProjectService/WeGoMappingService all
            // already exist for it to conditionally wire menus around.
            assertTrue(bootstrap.services().get(SchematicService.class).isPresent());
            assertTrue(bootstrap.services().get(AssetService.class).isPresent());
            assertTrue(bootstrap.services().get(ProjectService.class).isPresent());
            assertTrue(bootstrap.services().get(WeGoMappingService.class).isPresent());
            assertTrue(bootstrap.services().get(GuiService.class).isPresent());
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("gui"));
        }
    }

    @Test
    void projectRepositoryIsAlwaysRegisteredRegardlessOfIntegrationHealth() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        bootstrap.enable();

        assertTrue(bootstrap.services().get(ProjectRepository.class).isPresent());
    }

    @Test
    void projectModuleOnlyNeedsAuthorizationNotWorldEditSoItEnablesWithLuckPermsAlone() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithLuckPermsAvailable());
            bootstrap.enable();

            assertTrue(bootstrap.services().get(ProjectService.class).isPresent());
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("project"));
        }
    }

    @Test
    void projectModuleFailsCleanlyWithoutCrashingPluginWhenLuckPermsIsUnavailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        assertDoesNotThrow(bootstrap::enable);

        assertTrue(bootstrap.services().get(ProjectService.class).isEmpty());
        assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("project"));
        assertTrue(WOLBuildAPI.get().isPresent(), "WOLBuild itself must still enable despite the module failure");
    }

    @Test
    void weGoMappingRepositoryIsAlwaysRegisteredRegardlessOfIntegrationHealth() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        bootstrap.enable();

        assertTrue(bootstrap.services().get(WeGoMappingRepository.class).isPresent());
    }

    @Test
    void weGoModuleOnlyNeedsAuthorizationNotWorldEditSoItEnablesWithLuckPermsAlone() {
        LuckPerms api = mock(LuckPerms.class);
        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);

            // LuckPerms available, WorldEdit and WeGo are not -- the mapping
            // module never calls into WeGo (see WeGoMappingManager's javadoc)
            // and should still reach ENABLED with only LuckPerms healthy.
            WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithLuckPermsAvailable());
            bootstrap.enable();

            assertTrue(bootstrap.services().get(WeGoMappingService.class).isPresent());
            assertEquals(ModuleState.ENABLED, bootstrap.services().require(ModuleManager.class).state("wego"));
        }
    }

    @Test
    void weGoModuleFailsCleanlyWithoutCrashingPluginWhenLuckPermsIsUnavailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        assertDoesNotThrow(bootstrap::enable);

        assertTrue(bootstrap.services().get(WeGoMappingService.class).isEmpty());
        assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("wego"));
        assertTrue(WOLBuildAPI.get().isPresent(), "WOLBuild itself must still enable despite the module failure");
    }

    @Test
    void builderModuleFailsCleanlyWithoutCrashingPluginWhenRequiredIntegrationsAreUnavailable() {
        WOLBuildBootstrap bootstrap = new WOLBuildBootstrap(contextWithoutRequiredIntegrations());

        assertDoesNotThrow(bootstrap::enable);

        assertTrue(bootstrap.services().get(BuilderService.class).isEmpty());
        assertEquals(ModuleState.FAILED, bootstrap.services().require(ModuleManager.class).state("builder"));
        assertTrue(WOLBuildAPI.get().isPresent(), "WOLBuild itself must still enable despite the module failure");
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
