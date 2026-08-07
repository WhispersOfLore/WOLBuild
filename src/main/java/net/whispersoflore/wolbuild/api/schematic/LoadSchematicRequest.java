package net.whispersoflore.wolbuild.api.schematic;

import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;

import java.util.UUID;

/**
 * docs/features/Schematic-Load-System.md: {@code LoadRequest {actor,
 * schematicId, target, transform, projectId}}. No {@code transform} field
 * yet -- rotation/flip/scale support is a richer feature than this
 * foundation phase builds; {@code projectId} doesn't exist yet (Phase 8).
 */
public record LoadSchematicRequest(UUID schematicId, BlockPosition target) {
}
