package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.RecentsService;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.AssetRepository;
import net.whispersoflore.wolbuild.storage.FavoritesRepository;
import net.whispersoflore.wolbuild.storage.RecentsRepository;

/**
 * The Asset Library module (ADR-004). Also registers {@link FavoritesService}/
 * {@link RecentsService} -- docs/ARCHITECTURE_REVIEW.md module layout:
 * "Favorites and Recent Items are not modules... implemented as a shared
 * service consumed by every catalog UI." Asset Library is the first real
 * catalog, so it's the natural place to bring them up; they don't depend
 * on anything Asset-specific.
 */
public final class AssetModule implements Module {

    @Override
    public String id() {
        return "asset";
    }

    @Override
    public String name() {
        return "Asset Library";
    }

    @Override
    public void enable(ServiceRegistry services) {
        AuthorizationService authorization = services.require(AuthorizationService.class);
        AssetRepository assetRepository = services.require(AssetRepository.class);
        FavoritesRepository favoritesRepository = services.require(FavoritesRepository.class);
        RecentsRepository recentsRepository = services.require(RecentsRepository.class);
        WolLogger logger = services.require(WolLogger.class);

        services.register(AssetService.class, new AssetManager(authorization, assetRepository, logger));
        services.register(FavoritesService.class, new FavoritesManager(favoritesRepository));
        services.register(RecentsService.class, new RecentsManager(recentsRepository));
    }

    @Override
    public void disable() {
        // Nothing durable to flush; all state already lives in storage.
    }
}
