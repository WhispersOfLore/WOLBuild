package net.whispersoflore.wolbuild.api.schematic;

import java.time.Instant;
import java.util.UUID;

import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;

/**
 * A validated, not-yet-executed placement (ADR-005 "placement plan"; this
 * is the Schematic system's own, distinct from {@code BuilderSession.pendingPaste()}
 * -- it carries a durable {@code schematicId} and known dimensions, not
 * just clipboard bounds). Produced by {@code SchematicService#load},
 * consumed by {@code SchematicService#confirm}. Never executed until
 * confirmed -- ADR-005 forbids an immediate paste.
 */
public record SchematicPlacement(
        UUID placementId,
        UUID schematicId,
        UUID actorId,
        BlockPosition target,
        SchematicDimensions dimensions,
        Instant preparedAt
) {
}
