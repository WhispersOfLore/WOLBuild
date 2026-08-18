package net.whispersoflore.wolbuild.api.builder;

/**
 * A builder-session-scoped operation, dispatched by {@link BuilderService#submitOperation}.
 * {@code PASTE_REQUEST} is deliberately not {@code PASTE} -- it validates and
 * prepares (see {@link PreparedPaste}) but never executes a world change,
 * per ADR-005. Every other type here is safe to execute immediately: {@code SELECT}
 * and {@code COPY} don't mutate the world, {@code UNDO}/{@code REDO} only
 * reverse/restore changes already committed by WorldEdit's own history.
 * <p>
 * {@code SET_POSITION_1}/{@code SET_POSITION_2}/{@code CLEAR_SELECTION} are
 * the WorldEdit Tools wand/selection-menu primitives (docs/features/WorldEdit-Tools.md);
 * they act on the live WorldEdit selection the same way {@code //pos1},
 * {@code //pos2}, and {@code //sel} do. {@code SET_BLOCKS}/{@code REPLACE_BLOCKS}
 * are the "basic Set/Replace" operations from that same phase -- unlike
 * {@code PASTE_REQUEST} they execute immediately (no separate confirm step)
 * because they only ever affect the actor's own current selection, not an
 * arbitrary target elsewhere in the world.
 */
public enum BuilderOperationType {
    SELECT,
    COPY,
    PASTE_REQUEST,
    UNDO,
    REDO,
    SET_POSITION_1,
    SET_POSITION_2,
    CLEAR_SELECTION,
    SET_BLOCKS,
    REPLACE_BLOCKS
}
