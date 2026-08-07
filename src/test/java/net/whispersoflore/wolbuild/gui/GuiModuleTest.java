package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Service isolation, and (Phase 10 cleanup) proof that the GUI framework
 * itself and every feature-independent menu (Settings, Favorites) stay
 * available even when a feature-specific service like {@link BuilderService}
 * is absent -- only {@link AuthorizationService} remains a hard requirement.
 * Same contract as {@code BuilderModuleTest} for the one dependency that IS
 * still required.
 */
@ExtendWith(MockitoExtension.class)
class GuiModuleTest {

    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;
    @Mock
    private Plugin plugin;
    @Mock
    private BuilderService builder;
    @Mock
    private FavoritesService favorites;
    @Mock
    private AuthorizationService authorization;
    @Mock
    private IntegrationService integrations;
    @Mock
    private Player player;

    private ServiceRegistry baseRegistry() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, new WolLogger(Logger.getLogger("test"), () -> false));
        services.register(AuthorizationService.class, authorization);
        services.register(IntegrationService.class, integrations);
        return services;
    }

    @Test
    void enableThrowsWhenAuthorizationServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, new WolLogger(Logger.getLogger("test"), () -> false));
        services.register(BuilderService.class, builder);
        GuiModule module = new GuiModule(server, plugin);

        assertThrows(IllegalStateException.class, () -> module.enable(services));
        assertTrue(services.get(GuiService.class).isEmpty());
    }

    @Test
    void enableSucceedsWithoutBuilderServiceRegisteringGuiServiceAnyway() {
        // Phase 10 cleanup: GuiModule no longer requires BuilderService --
        // its absence (e.g. WorldEdit down) must not prevent the GUI
        // framework itself from starting.
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        ServiceRegistry services = baseRegistry();
        GuiModule module = new GuiModule(server, plugin);

        module.enable(services);

        assertTrue(services.get(GuiService.class).isPresent());
        assertTrue(services.get(NotificationService.class).isPresent());
    }

    @Test
    void enableRegistersGuiAndNotificationServicesWhenAuthorizationServiceIsPresent() {
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        ServiceRegistry services = baseRegistry();
        services.register(BuilderService.class, builder);
        GuiModule module = new GuiModule(server, plugin);

        module.enable(services);

        assertTrue(services.get(GuiService.class).isPresent());
        assertTrue(services.get(NotificationService.class).isPresent());
    }

    @Test
    void enableSucceedsWithNoFeatureServicesAtAllRegisteringOnlySettingsAndFavoritesWhereApplicable() {
        // Schematic/Asset/Project/WeGo/Builder services absent (e.g. every
        // optional/feature-specific integration is unavailable) must not
        // prevent GuiModule from enabling -- those menus simply aren't
        // registered, matching "hidden modules produce no dead entry".
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        ServiceRegistry services = baseRegistry();
        GuiModule module = new GuiModule(server, plugin);

        module.enable(services);

        assertTrue(services.get(GuiService.class).isPresent());
    }

    @Test
    void openingBuilderMenuIsANoOpWhenBuilderServiceIsAbsent() {
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        ServiceRegistry services = baseRegistry(); // no BuilderService registered
        GuiModule module = new GuiModule(server, plugin);
        module.enable(services);
        GuiService gui = services.require(GuiService.class);
        lenient().when(player.getUniqueId()).thenReturn(UUID.randomUUID());

        gui.openMenu(player, "builder");

        verify(player, never()).openInventory(any(Inventory.class));
    }

    @Test
    void openingBuilderMenuReachesAuthorizationWhenBuilderServiceIsPresent() {
        // Proves the menu is genuinely registered (GuiManager.openMenu only
        // calls authorize() after finding it in MenuRegistry) without
        // exercising WolMenu#render, which needs a live Paper server for
        // real ItemStack construction -- the same limitation BuilderMenuTest/
        // MainMenuTest already document. Denying the permission short-circuits
        // openMenu() before render() ever runs.
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        ServiceRegistry services = baseRegistry();
        services.register(BuilderService.class, builder);
        GuiModule module = new GuiModule(server, plugin);
        module.enable(services);
        GuiService gui = services.require(GuiService.class);

        UUID playerId = UUID.randomUUID();
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.builder.mode")))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));

        gui.openMenu(player, "builder");

        verify(authorization).authorize(new AuthorizationRequest(playerId, "wolbuild.builder.mode"));
        verify(player, never()).openInventory(any(Inventory.class));
    }

    @Test
    void openingSettingsMenuReachesAuthorizationEvenWithNoFeatureServicesPresent() {
        // Settings has no feature-service dependency at all, so it must
        // always be registered whenever GuiModule itself enables.
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        ServiceRegistry services = baseRegistry(); // no feature services at all
        GuiModule module = new GuiModule(server, plugin);
        module.enable(services);
        GuiService gui = services.require(GuiService.class);

        UUID playerId = UUID.randomUUID();
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.use")))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));

        gui.openMenu(player, "settings");

        verify(authorization).authorize(new AuthorizationRequest(playerId, "wolbuild.use"));
        verify(player, never()).openInventory(any(Inventory.class));
    }

    @Test
    void favoritesMenuRegistersFromFavoritesServiceAloneWithoutSchematicOrAssetService() {
        // FavoritesMenu's real dependency is FavoritesService; SchematicService/
        // AssetService are only optional display-name resolvers with a raw-id
        // fallback (see FavoritesMenu), not hard prerequisites -- it must stay
        // reachable even when neither of those exists.
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        ServiceRegistry services = baseRegistry();
        services.register(FavoritesService.class, favorites);
        GuiModule module = new GuiModule(server, plugin);
        module.enable(services);
        GuiService gui = services.require(GuiService.class);

        UUID playerId = UUID.randomUUID();
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.use")))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));

        gui.openMenu(player, "favorites");

        verify(authorization).authorize(new AuthorizationRequest(playerId, "wolbuild.use"));
        verify(player, never()).openInventory(any(Inventory.class));
    }

    @Test
    void disableDoesNotThrow() {
        GuiModule module = new GuiModule(server, plugin);

        module.disable();
    }
}
