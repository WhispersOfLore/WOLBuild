package net.whispersoflore.wolbuild.api.schematic;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * WOLBuild's sole entry point onto the schematic workflow (ADR-005). GUI
 * and command code call this instead of touching {@code WorldEditService}
 * or storage directly -- this is where selection/capture, validation,
 * durable record, placement plan, confirmation, and commit are actually
 * sequenced.
 * <p>
 * {@link #load} never places anything -- it only produces a
 * {@link SchematicPlacement} awaiting {@link #confirm}. This is the one
 * hard rule the whole system exists to enforce: no destructive placement
 * without confirmation.
 */
public interface SchematicService {

    SaveSchematicResult save(Player player, SaveSchematicRequest request);

    Optional<SchematicRecord> get(UUID schematicId);

    /** Every schematic owned by {@code ownerId}, newest first. No pagination/search -- the full browser is a later phase. */
    List<SchematicRecord> listByOwner(UUID ownerId);

    LoadSchematicResult load(Player player, LoadSchematicRequest request);

    /** Executes a previously-prepared placement. The only method in this service that mutates the world. */
    CommitPlacementResult confirm(Player player, UUID placementId);

    /** Discards a prepared placement without executing it. */
    void cancel(UUID placementId);
}
