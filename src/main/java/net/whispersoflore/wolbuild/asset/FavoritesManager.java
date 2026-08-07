package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.storage.FavoritesRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * The real {@link FavoritesService} implementation. Deliberately has no
 * permission checks of its own -- docs/features/Favorites-System.md:
 * "access is rechecked when displayed/used," i.e. by whichever catalog
 * resolves the opaque resource, not by this cross-cutting overlay.
 */
public final class FavoritesManager implements FavoritesService {

    private final FavoritesRepository repository;

    public FavoritesManager(FavoritesRepository repository) {
        this.repository = repository;
    }

    @Override
    public void add(UUID playerId, String resourceType, UUID resourceId) {
        repository.add(new FavoriteRecord(playerId, resourceType, resourceId, Instant.now())).join();
    }

    @Override
    public void remove(UUID playerId, String resourceType, UUID resourceId) {
        repository.remove(playerId, resourceType, resourceId).join();
    }

    @Override
    public List<FavoriteRecord> list(UUID playerId) {
        return repository.list(playerId).join();
    }
}
