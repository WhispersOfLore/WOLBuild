package net.whispersoflore.wolbuild.api.schematic;

import java.util.List;
import java.util.UUID;

/**
 * docs/features/Schematic-Save-System.md: {@code SaveRequest {actor,
 * selectionRef, name, scope, tags, projectId}}. The actor is supplied
 * separately (a live {@code Player}, needed by {@code WorldEditService});
 * {@code selectionRef} is implicit -- the actor's current WorldEdit
 * selection.
 *
 * @param projectId nullable; required when {@code scope} is {@link SchematicScope#PROJECT} (Phase 8).
 */
public record SaveSchematicRequest(String name, SchematicScope scope, List<String> tags, UUID projectId) {
}
