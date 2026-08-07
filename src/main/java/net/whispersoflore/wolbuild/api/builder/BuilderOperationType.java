package net.whispersoflore.wolbuild.api.builder;

/**
 * A builder-session-scoped operation, dispatched by {@link BuilderService#submitOperation}.
 * {@code PASTE_REQUEST} is deliberately not {@code PASTE} -- it validates and
 * prepares (see {@link PreparedPaste}) but never executes a world change,
 * per ADR-005. Every other type here is safe to execute immediately: {@code SELECT}
 * and {@code COPY} don't mutate the world, {@code UNDO}/{@code REDO} only
 * reverse/restore changes already committed by WorldEdit's own history.
 */
public enum BuilderOperationType {
    SELECT,
    COPY,
    PASTE_REQUEST,
    UNDO,
    REDO
}
