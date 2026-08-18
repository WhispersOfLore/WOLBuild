package net.whispersoflore.wolbuild.builder;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.ConfigManager;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.ToolsConfig;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Service isolation: BuilderModule must not silently half-work when a
 * required service is missing -- it must fail loudly enough for
 * ModuleManager's existing failure-isolation contract to catch it.
 */
@ExtendWith(MockitoExtension.class)
class BuilderModuleTest {

    @Mock
    private Server server;
    @Mock
    private WorldEditService worldEdit;
    @Mock
    private AuthorizationService authorization;
    @Mock
    private ConfigManager configManager;

    @Test
    void enableThrowsWhenWorldEditServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, new WolLogger(Logger.getLogger("test"), () -> false));
        services.register(AuthorizationService.class, authorization);
        BuilderModule module = new BuilderModule(server);

        assertThrows(IllegalStateException.class, () -> module.enable(services));
        assertTrue(services.get(BuilderService.class).isEmpty());
    }

    @Test
    void enableThrowsWhenAuthorizationServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, new WolLogger(Logger.getLogger("test"), () -> false));
        services.register(WorldEditService.class, worldEdit);
        BuilderModule module = new BuilderModule(server);

        assertThrows(IllegalStateException.class, () -> module.enable(services));
        assertTrue(services.get(BuilderService.class).isEmpty());
    }

    @Test
    void enableRegistersBuilderServiceWhenBothRequiredServicesArePresent() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, new WolLogger(Logger.getLogger("test"), () -> false));
        services.register(WorldEditService.class, worldEdit);
        services.register(AuthorizationService.class, authorization);
        lenient().when(configManager.tools()).thenReturn(ToolsConfig.defaults());
        services.register(ConfigManager.class, configManager);
        BuilderModule module = new BuilderModule(server);

        module.enable(services);

        assertTrue(services.get(BuilderService.class).isPresent());
    }

    @Test
    void disableDoesNotThrow() {
        BuilderModule module = new BuilderModule(server);

        module.disable();
    }
}
