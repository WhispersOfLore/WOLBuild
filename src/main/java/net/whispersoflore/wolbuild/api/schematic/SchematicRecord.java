package net.whispersoflore.wolbuild.api.schematic;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Durable schematic metadata (docs/features/Schematic-Library.md:
 * {@code SchematicRecord {id, name, owner, scope, format, checksum,
 * dimensions, tags, policy, payloadRef, version}}). Metadata only -- the
 * payload lives in {@code SchematicRepository}'s separate payload store,
 * never inline here (docs/ARCHITECTURE_REVIEW.md "Storage recommendation").
 * {@code format} isn't a stored field: this project only ever writes the
 * Sponge Schematic v3 format (see {@code WorldEditAdapter}), so there is
 * nothing to vary yet. {@code policy} beyond {@code scope}/{@code owner}/
 * {@code projectId} doesn't exist -- a project role only ever narrows
 * access on top of the standard permission nodes (ADR-007), it never
 * grants extra policy this record would need to carry.
 *
 * @param projectId nullable; set only when {@code scope} is {@link SchematicScope#PROJECT} (Phase 8).
 */
public record SchematicRecord(
        UUID id,
        String name,
        UUID owner,
        SchematicScope scope,
        UUID projectId,
        List<String> tags,
        SchematicDimensions dimensions,
        String checksum,
        int version,
        Instant createdAt
) {
}
