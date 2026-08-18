package net.whispersoflore.wolbuild.api.builder;

import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;

/**
 * A request submitted to {@link BuilderService#submitOperation}. The actor
 * is supplied separately (a live {@link org.bukkit.entity.Player}, needed
 * by {@code WorldEditService}), not carried here.
 *
 * @param target  meaningful for {@link BuilderOperationType#PASTE_REQUEST} (paste target),
 *                {@link BuilderOperationType#SET_POSITION_1}, and {@link BuilderOperationType#SET_POSITION_2}
 *                (the position to set); null otherwise
 * @param pattern WorldEdit pattern input, meaningful for {@link BuilderOperationType#SET_BLOCKS}
 *                and {@link BuilderOperationType#REPLACE_BLOCKS}; null otherwise
 * @param mask    WorldEdit mask input, meaningful only for {@link BuilderOperationType#REPLACE_BLOCKS}; null otherwise
 */
public record BuilderOperationRequest(BuilderOperationType type, BlockPosition target, String pattern, String mask) {

    public static BuilderOperationRequest select() {
        return new BuilderOperationRequest(BuilderOperationType.SELECT, null, null, null);
    }

    public static BuilderOperationRequest copy() {
        return new BuilderOperationRequest(BuilderOperationType.COPY, null, null, null);
    }

    public static BuilderOperationRequest pasteRequest(BlockPosition target) {
        return new BuilderOperationRequest(BuilderOperationType.PASTE_REQUEST, target, null, null);
    }

    public static BuilderOperationRequest undo() {
        return new BuilderOperationRequest(BuilderOperationType.UNDO, null, null, null);
    }

    public static BuilderOperationRequest redo() {
        return new BuilderOperationRequest(BuilderOperationType.REDO, null, null, null);
    }

    public static BuilderOperationRequest setPosition1(BlockPosition position) {
        return new BuilderOperationRequest(BuilderOperationType.SET_POSITION_1, position, null, null);
    }

    public static BuilderOperationRequest setPosition2(BlockPosition position) {
        return new BuilderOperationRequest(BuilderOperationType.SET_POSITION_2, position, null, null);
    }

    public static BuilderOperationRequest clearSelection() {
        return new BuilderOperationRequest(BuilderOperationType.CLEAR_SELECTION, null, null, null);
    }

    public static BuilderOperationRequest setBlocks(String pattern) {
        return new BuilderOperationRequest(BuilderOperationType.SET_BLOCKS, null, pattern, null);
    }

    public static BuilderOperationRequest replaceBlocks(String mask, String pattern) {
        return new BuilderOperationRequest(BuilderOperationType.REPLACE_BLOCKS, null, pattern, mask);
    }
}
