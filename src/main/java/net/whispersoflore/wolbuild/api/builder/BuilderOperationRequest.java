package net.whispersoflore.wolbuild.api.builder;

import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;

/**
 * A request submitted to {@link BuilderService#submitOperation}. The actor
 * is supplied separately (a live {@link org.bukkit.entity.Player}, needed
 * by {@code WorldEditService}), not carried here.
 *
 * @param target only meaningful for {@link BuilderOperationType#PASTE_REQUEST}; null otherwise
 */
public record BuilderOperationRequest(BuilderOperationType type, BlockPosition target) {

    public static BuilderOperationRequest select() {
        return new BuilderOperationRequest(BuilderOperationType.SELECT, null);
    }

    public static BuilderOperationRequest copy() {
        return new BuilderOperationRequest(BuilderOperationType.COPY, null);
    }

    public static BuilderOperationRequest pasteRequest(BlockPosition target) {
        return new BuilderOperationRequest(BuilderOperationType.PASTE_REQUEST, target);
    }

    public static BuilderOperationRequest undo() {
        return new BuilderOperationRequest(BuilderOperationType.UNDO, null);
    }

    public static BuilderOperationRequest redo() {
        return new BuilderOperationRequest(BuilderOperationType.REDO, null);
    }
}
