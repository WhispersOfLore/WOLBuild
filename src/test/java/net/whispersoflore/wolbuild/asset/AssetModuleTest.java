package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.RecentsService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.AssetRepository;
import net.whispersoflore.wolbuild.storage.FavoritesRepository;
import net.whispersoflore.wolbuild.storage.RecentsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Service isolation, same contract as every other module test in this project.
 */
@ExtendWith(MockitoExtension.class)
class AssetModuleTest {

    @Mock
    private AuthorizationService authorization;
    @Mock
    private AssetRepository assetRepository;
    @Mock
    private FavoritesRepository favoritesRepository;
    @Mock
    private RecentsRepository recentsRepository;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    @Test
    void enableThrowsWhenAuthorizationServiceIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AssetRepository.class, assetRepository);
        services.register(FavoritesRepository.class, favoritesRepository);
        services.register(RecentsRepository.class, recentsRepository);

        assertThrows(IllegalStateException.class, () -> new AssetModule().enable(services));
    }

    @Test
    void enableThrowsWhenAssetRepositoryIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);
        services.register(FavoritesRepository.class, favoritesRepository);
        services.register(RecentsRepository.class, recentsRepository);

        assertThrows(IllegalStateException.class, () -> new AssetModule().enable(services));
    }

    @Test
    void enableThrowsWhenFavoritesRepositoryIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);
        services.register(AssetRepository.class, assetRepository);
        services.register(RecentsRepository.class, recentsRepository);

        assertThrows(IllegalStateException.class, () -> new AssetModule().enable(services));
    }

    @Test
    void enableThrowsWhenRecentsRepositoryIsMissing() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);
        services.register(AssetRepository.class, assetRepository);
        services.register(FavoritesRepository.class, favoritesRepository);

        assertThrows(IllegalStateException.class, () -> new AssetModule().enable(services));
    }

    @Test
    void enableRegistersAllThreeServicesWhenEveryDependencyIsPresent() {
        ServiceRegistry services = new ServiceRegistry();
        services.register(WolLogger.class, logger());
        services.register(AuthorizationService.class, authorization);
        services.register(AssetRepository.class, assetRepository);
        services.register(FavoritesRepository.class, favoritesRepository);
        services.register(RecentsRepository.class, recentsRepository);

        new AssetModule().enable(services);

        assertTrue(services.get(AssetService.class).isPresent());
        assertTrue(services.get(FavoritesService.class).isPresent());
        assertTrue(services.get(RecentsService.class).isPresent());
    }

    @Test
    void disableDoesNotThrow() {
        new AssetModule().disable();
    }
}
