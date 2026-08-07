package net.whispersoflore.wolbuild.api.catalog;

import java.util.List;
import java.util.UUID;

/**
 * Personal navigation aid, never an access grant (docs/features/Recent-Items.md).
 * Recording a use is fire-and-forget from the caller's perspective --
 * catalogs call {@link #record} after a successful use, not as part of
 * permission evaluation.
 */
public interface RecentsService {

    void record(UUID playerId, String resourceType, UUID resourceId);

    /** Newest first, capped at {@code limit}. */
    List<RecentEntry> list(UUID playerId, int limit);

    void clear(UUID playerId);
}
