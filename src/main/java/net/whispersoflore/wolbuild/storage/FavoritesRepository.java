package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface FavoritesRepository {

    CompletableFuture<Void> add(FavoriteRecord record);

    CompletableFuture<Void> remove(UUID playerId, String resourceType, UUID resourceId);

    /** Newest first. */
    CompletableFuture<List<FavoriteRecord>> list(UUID playerId);
}
