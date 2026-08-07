package net.whispersoflore.wolbuild.api.worldedit;

import org.bukkit.entity.Player;

import java.util.Optional;

/**
 * WOLBuild's sole entry point onto WorldEdit capability (docs/references/WorldEdit.md,
 * docs/api/Plugin-Hooks.md). The Builder Engine, GUI, and every future
 * module call this instead of WorldEdit's own API -- no WorldEdit type ever
 * crosses this boundary, only {@link org.bukkit.entity.Player} (already a
 * WOLBuild-wide dependency) and this package's provider-neutral records.
 * <p>
 * Every method must be called from the same thread WorldEdit's own commands
 * run on (Paper's main thread) -- this mirrors WorldEdit's own threading
 * contract for its built-in {@code //copy}/{@code //paste}/{@code //undo}
 * commands, not an invented one. Async scheduling around a call into this
 * service (queueing, cancellation, correlation IDs) is the Schematic/
 * Placement module's job (ADR-005), built on top of this synchronous
 * primitive, not this adapter's.
 * <p>
 * Every method degrades to a fail-safe return (empty {@link Optional} or a
 * failed {@link OperationResult}) when WorldEdit is unavailable -- never an
 * exception. Callers only need to branch on the return value, exactly like
 * {@link net.whispersoflore.wolbuild.api.authorization.PermissionResolver}.
 */
public interface WorldEditService {

    boolean isAvailable();

    /** The actor's current selection, or empty when undefined or WorldEdit is unavailable. */
    Optional<RegionBounds> currentSelection(Player player);

    /** Copies the actor's current selection into their WorldEdit clipboard. */
    OperationResult copySelectionToClipboard(Player player);

    /** Bounds of what's currently on the actor's clipboard, or empty when there is none. */
    Optional<RegionBounds> clipboardBounds(Player player);

    /** Pastes the actor's current clipboard. Fails if the clipboard is empty. */
    OperationResult paste(Player player, PasteOptions options);

    OperationResult undo(Player player);

    OperationResult redo(Player player);

    /** Drops the actor's WorldEdit session (selection, clipboard, history). */
    void clearSession(Player player);

    /**
     * Serializes the actor's current selection to durable schematic bytes
     * (Sponge Schematic format), independent of whatever's currently on
     * their clipboard. Empty when no selection is defined or serialization
     * fails. Used by the Schematic Save workflow (ADR-005) -- never called
     * directly by GUI or command code.
     */
    Optional<byte[]> captureSelectionAsSchematic(Player player);

    /**
     * Deserializes schematic bytes and sets them as the actor's WorldEdit
     * clipboard, ready for {@link #paste}. Does not paste anything itself --
     * the Schematic Load workflow only calls {@link #paste} after its own
     * preview/confirmation gate passes (ADR-005: loading "never means an
     * immediate paste").
     */
    OperationResult loadSchematicIntoClipboard(Player player, byte[] data);
}
