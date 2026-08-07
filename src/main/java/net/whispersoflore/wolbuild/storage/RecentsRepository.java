package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.catalog.RecentEntry;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface RecentsRepository {

    /** Inserts or, if the resource is already recent for this player, updates its {@code lastUsedAt}. */
    CompletableFuture<Void> recordUse(RecentEntry entry);

    /** Newest first, capped at {@code limit}. */
    CompletableFuture<List<RecentEntry>> list(UUID playerId, int limit);

    CompletableFuture<Void> clear(UUID playerId);
}
