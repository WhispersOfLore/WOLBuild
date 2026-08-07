package net.whispersoflore.wolbuild.api.builder;

import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;

import java.time.Instant;
import java.util.UUID;

/**
 * Authoritative server-side builder session state (docs/features/Builder-Mode.md:
 * {@code BuilderSession {id, actor, state, projectId, permissionsRevision,
 * inventoryHandle, startedAt}}). Immutable snapshot, replaced wholesale on
 * every transition -- the same pattern {@code IntegrationStatus}/{@code ModuleState}
 * already use elsewhere, so a manager can hold mutable state without the
 * session type itself being mutable.
 * <p>
 * {@code inventoryHandle} from the documented data model is not present
 * here: it names real Bukkit-inventory snapshot/restore mechanics, which
 * belong to the managed-tools/HUD phase that actually swaps a player's
 * hotbar -- not built yet (explicitly excluded from Phase 4).
 *
 * @param projectId          nullable; a project role layers on top of, never replaces,
 *                            LuckPerms authorization (docs/PERMISSIONS.md) -- Projects
 *                            themselves don't exist until Phase 8, so this is always
 *                            null today.
 * @param permissionsRevision a simple counter, not yet wired to live LuckPerms
 *                            change events (no such listener exists yet); every
 *                            operation still always re-authorizes regardless.
 * @param activeTool         nullable tool id; the full {@code ToolDefinition} registry
 *                            (docs/features/Builder-Tools.md) is a later phase, this is
 *                            just session-state bookkeeping for whichever id a future
 *                            caller sets.
 * @param selection          nullable; set by the {@code SELECT} operation, a snapshot
 *                            decoupled from WorldEdit's own live selection.
 * @param pendingPaste       nullable; set by {@code PASTE_REQUEST}, consumed by Phase 6.
 */
public record BuilderSession(
        UUID id,
        UUID actorId,
        BuilderSessionState state,
        String projectId,
        long permissionsRevision,
        Instant startedAt,
        String activeTool,
        RegionBounds selection,
        PreparedPaste pendingPaste
) {
    public static BuilderSession start(UUID actorId) {
        return new BuilderSession(UUID.randomUUID(), actorId, BuilderSessionState.ACTIVE,
                null, 0L, Instant.now(), null, null, null);
    }

    public BuilderSession withSelection(RegionBounds newSelection) {
        return new BuilderSession(id, actorId, state, projectId, permissionsRevision, startedAt,
                activeTool, newSelection, pendingPaste);
    }

    public BuilderSession withPendingPaste(PreparedPaste newPendingPaste) {
        return new BuilderSession(id, actorId, state, projectId, permissionsRevision, startedAt,
                activeTool, selection, newPendingPaste);
    }

    public BuilderSession withActiveTool(String newActiveTool) {
        return new BuilderSession(id, actorId, state, projectId, permissionsRevision, startedAt,
                newActiveTool, selection, pendingPaste);
    }

    public BuilderSession withState(BuilderSessionState newState) {
        return new BuilderSession(id, actorId, newState, projectId, permissionsRevision, startedAt,
                activeTool, selection, pendingPaste);
    }
}
