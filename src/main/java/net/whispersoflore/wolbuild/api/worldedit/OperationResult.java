package net.whispersoflore.wolbuild.api.worldedit;

/**
 * Outcome of a single WorldEdit-backed operation (copy/paste/undo/redo).
 * Never throws a WorldEdit exception type across the adapter boundary --
 * every failure (provider absent, no selection, empty clipboard, provider
 * error) is reported this way instead.
 */
public record OperationResult(boolean success, long affectedBlocks, String errorMessage) {

    public static OperationResult success(long affectedBlocks) {
        return new OperationResult(true, affectedBlocks, null);
    }

    public static OperationResult failure(String errorMessage) {
        return new OperationResult(false, 0, errorMessage);
    }
}
