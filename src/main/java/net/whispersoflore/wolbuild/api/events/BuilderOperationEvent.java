package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired after WOLBuild's own permission check passes but before an
 * operation executes. Same veto-only contract as {@link BuilderSessionStartEvent}.
 */
public class BuilderOperationEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player actor;
    private final BuilderOperationType type;
    private boolean cancelled;

    public BuilderOperationEvent(Player actor, BuilderOperationType type) {
        this.actor = actor;
        this.type = type;
    }

    public Player actor() {
        return actor;
    }

    public BuilderOperationType type() {
        return type;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
