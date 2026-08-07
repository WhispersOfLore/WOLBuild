package net.whispersoflore.wolbuild.schematic;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.SchematicRepository;
import org.bukkit.Server;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Service isolation, same contract as BuilderModuleTest/GuiModuleTest:
 * enable() must fail loudly when a required service is missing, not
 * half-work.
 */
@ExtendWith(MockitoExtension.class)
class SchematicModuleTest {

    @Mock
    private Server server;
    @Mock
    private WorldEditService worldEdit;
    @Mock
    private AuthorizationService authorization;
    @Mock
    private SchematicRepository repository;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    @Test
    void enableThrowsWhenWorldEditServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);
        services.register(SchematicRepository.class, repository);
        SchematicModule module = new SchematicModule(server);

        assertThrows(IllegalStateException.class, () -> module.enable(services));
        assertTrue(services.get(SchematicService.class).isEmpty());
    }

    @Test
    void enableThrowsWhenAuthorizationServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(WorldEditService.class, worldEdit);
        services.register(SchematicRepository.class, repository);
        SchematicModule module = new SchematicModule(server);

        assertThrows(IllegalStateException.class, () -> module.enable(services));
        assertTrue(services.get(SchematicService.class).isEmpty());
    }

    @Test
    void enableThrowsWhenSchematicRepositoryIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(WorldEditService.class, worldEdit);
        services.register(AuthorizationService.class, authorization);
        SchematicModule module = new SchematicModule(server);

        assertThrows(IllegalStateException.class, () -> module.enable(services));
        assertTrue(services.get(SchematicService.class).isEmpty());
    }

    @Test
    void enableRegistersSchematicServiceWhenAllRequiredServicesArePresent() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(WorldEditService.class, worldEdit);
        services.register(AuthorizationService.class, authorization);
        services.register(SchematicRepository.class, repository);
        SchematicModule module = new SchematicModule(server);

        module.enable(services);

        assertTrue(services.get(SchematicService.class).isPresent());
    }

    @Test
    void disableDoesNotThrow() {
        SchematicModule module = new SchematicModule(server);

        module.disable();
    }
}
