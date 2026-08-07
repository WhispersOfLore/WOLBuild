package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired after an operation has finished executing -- observational only,
 * carries only the outcome, never internal state (docs/api/Events.md).
 * This is the future GUI's integration point for refreshing HUD/menu state
 * after an action.
 */
public class BuilderOperationCompletedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player actor;
    private final BuilderOperationType type;
    private final boolean success;

    public BuilderOperationCompletedEvent(Player actor, BuilderOperationType type, boolean success) {
        this.actor = actor;
        this.type = type;
        this.success = success;
    }

    public Player actor() {
        return actor;
    }

    public BuilderOperationType type() {
        return type;
    }

    public boolean success() {
        return success;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
