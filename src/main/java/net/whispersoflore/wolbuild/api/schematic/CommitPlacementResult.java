package net.whispersoflore.wolbuild.api.schematic;

/**
 * Outcome of {@code SchematicService#confirm} -- the only point in the
 * Schematic system that actually mutates the world (ADR-005).
 */
public record CommitPlacementResult(boolean success, String reasonCode, String message, long affectedBlocks) {

    public static CommitPlacementResult success(long affectedBlocks) {
        return new CommitPlacementResult(true, "placement-committed", null, affectedBlocks);
    }

    public static CommitPlacementResult failure(String reasonCode, String message) {
        return new CommitPlacementResult(false, reasonCode, message, 0);
    }
}
