package net.whispersoflore.wolbuild.api.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired after WOLBuild's own authorization check passes but before a
 * builder session is actually created (docs/api/Events.md: "Cancellable
 * before state changes where policy permits"). An extension may still veto
 * the start for its own reasons; it can never grant one WOLBuild's own
 * check already denied (docs/api/Extensions.md: "cannot override WOLBuild
 * core authority").
 */
public class BuilderSessionStartEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player actor;
    private boolean cancelled;

    public BuilderSessionStartEvent(Player actor) {
        this.actor = actor;
    }

    public Player actor() {
        return actor;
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
