package net.whispersoflore.wolbuild.wego;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.WeGoMappingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class WeGoModuleTest {

    @Mock
    private AuthorizationService authorization;
    @Mock
    private WeGoMappingRepository repository;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    @Test
    void enableThrowsWhenAuthorizationServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(WeGoMappingRepository.class, repository);

        assertThrows(IllegalStateException.class, () -> new WeGoModule().enable(services));
    }

    @Test
    void enableThrowsWhenWeGoMappingRepositoryIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);

        assertThrows(IllegalStateException.class, () -> new WeGoModule().enable(services));
    }

    @Test
    void enableRegistersWeGoMappingServiceWhenBothDependenciesArePresent() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);
        services.register(WeGoMappingRepository.class, repository);

        new WeGoModule().enable(services);

        assertTrue(services.get(WeGoMappingService.class).isPresent());
    }

    @Test
    void disableDoesNotThrow() {
        new WeGoModule().disable();
    }
}
