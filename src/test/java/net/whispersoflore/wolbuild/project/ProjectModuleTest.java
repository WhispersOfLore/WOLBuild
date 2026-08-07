package net.whispersoflore.wolbuild.project;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.ProjectRepository;
import org.bukkit.Server;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class ProjectModuleTest {

    @Mock
    private Server server;
    @Mock
    private AuthorizationService authorization;
    @Mock
    private ProjectRepository repository;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    @Test
    void enableThrowsWhenAuthorizationServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(ProjectRepository.class, repository);

        assertThrows(IllegalStateException.class, () -> new ProjectModule(server).enable(services));
    }

    @Test
    void enableThrowsWhenProjectRepositoryIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);

        assertThrows(IllegalStateException.class, () -> new ProjectModule(server).enable(services));
    }

    @Test
    void enableRegistersProjectServiceWhenBothDependenciesArePresent() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);
        services.register(ProjectRepository.class, repository);

        new ProjectModule(server).enable(services);

        assertTrue(services.get(ProjectService.class).isPresent());
    }

    @Test
    void disableDoesNotThrow() {
        new ProjectModule(server).disable();
    }
}
