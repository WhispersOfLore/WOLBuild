package net.whispersoflore.wolbuild.schematic;

import net.whispersoflore.wolbuild.api.schematic.SchematicPlacement;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure in-memory registry of prepared-but-not-yet-confirmed placements --
 * same shape as {@code BuilderSessionManager}/{@code MenuContextManager}.
 * No permission, WorldEdit, or storage concerns here; {@link SchematicManager}
 * composes this with those.
 */
public final class PendingPlacementTracker {

    private final Map<UUID, SchematicPlacement> placements = new ConcurrentHashMap<>();

    public void put(SchematicPlacement placement) {
        placements.put(placement.placementId(), placement);
    }

    public Optional<SchematicPlacement> get(UUID placementId) {
        return Optional.ofNullable(placements.get(placementId));
    }

    public Optional<SchematicPlacement> remove(UUID placementId) {
        return Optional.ofNullable(placements.remove(placementId));
    }
}
