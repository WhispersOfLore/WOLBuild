package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player pending "apply a pattern to my selection" action, shared
 * between {@link SelectionMenu}, {@link MaskMenu}, and {@link PatternLibraryMenu}
 * (docs/features/WorldEdit-Tools.md "Set/Replace" GUI workflow: choose the
 * operation, optionally choose a mask, then choose a pattern -- the pattern
 * click is what actually executes). Presentation-layer state only, same
 * category as {@code MenuContext}/{@code SchematicMenu}'s own pending-placement
 * map -- not builder/session state.
 */
public final class ToolActionTracker {

    /** @param mask only meaningful when {@code type} is {@code REPLACE_BLOCKS}; null otherwise */
    public record PendingAction(BuilderOperationType type, String mask) {
    }

    private final Map<UUID, PendingAction> pending = new ConcurrentHashMap<>();

    public void set(UUID playerId, PendingAction action) {
        pending.put(playerId, action);
    }

    public Optional<PendingAction> get(UUID playerId) {
        return Optional.ofNullable(pending.get(playerId));
    }

    public void clear(UUID playerId) {
        pending.remove(playerId);
    }
}
