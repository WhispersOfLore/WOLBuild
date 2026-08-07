package net.whispersoflore.wolbuild.api.catalog;

import java.time.Instant;
import java.util.UUID;

/**
 * docs/features/Recent-Items.md: {@code RecentEntry {playerUuid,
 * resourceType, resourceId, lastUsedAt, ordinal}} minus {@code ordinal} --
 * ordering is purely by {@code lastUsedAt} descending. Opaque IDs only;
 * "never an access grant" (the doc's own words) -- resolving what a
 * recent entry actually points to always goes back through the owning
 * catalog's normal permission checks.
 */
public record RecentEntry(UUID playerId, String resourceType, UUID resourceId, Instant lastUsedAt) {
}
