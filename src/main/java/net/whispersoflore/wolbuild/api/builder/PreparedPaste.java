package net.whispersoflore.wolbuild.api.builder;

import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;

import java.time.Instant;
import java.util.UUID;

/**
 * The output of a {@code PASTE_REQUEST} operation -- validated and ready,
 * but never executed by the Builder Engine (ADR-005: "Paste always creates
 * a placement plan routed through Preview/Placement confirmation," and
 * "delegating all lifecycle ownership to WorldEdit was rejected"). This is
 * the hand-off point: the Schematic/Placement module (Phase 6) reads a
 * session's {@link BuilderSession#pendingPaste()}, builds its real
 * placement plan/preview from it, and only then calls
 * {@code WorldEditService.paste(...)} once its own policy (preview,
 * confirmation, limits) passes.
 */
public record PreparedPaste(UUID sessionId, UUID actorId, BlockPosition target, RegionBounds clipboardBounds, Instant preparedAt) {
}
