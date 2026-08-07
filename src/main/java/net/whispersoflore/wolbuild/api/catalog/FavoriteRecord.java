package net.whispersoflore.wolbuild.api.catalog;

import java.time.Instant;
import java.util.UUID;

/**
 * docs/features/Favorites-System.md: {@code Favorite {playerUuid,
 * resourceType, resourceId, createdAt, ordinal}} minus {@code ordinal} --
 * this foundation lists favorites newest-first (by {@code createdAt}),
 * matching {@code RecentEntry}'s ordering; a manually-reorderable list is a
 * later refinement, not requested yet. Stores no copied resource metadata
 * -- {@code resourceType}/{@code resourceId} are opaque, resolved live by
 * whichever catalog owns that type (e.g. {@code "schematic"}, {@code "asset"}).
 */
public record FavoriteRecord(UUID playerId, String resourceType, UUID resourceId, Instant createdAt) {
}
