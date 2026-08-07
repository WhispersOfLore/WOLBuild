package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.schematic.SchematicPlacement;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Placement family (docs/api/Events.md: "Plan event is cancellable").
 * Fired once a {@link SchematicPlacement} has been prepared, before it's
 * handed back to the caller -- an extension may still veto it for its own
 * reasons, never grant one WOLBuild's own checks already denied.
 */
public class SchematicPlacementPlanEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final SchematicPlacement placement;
    private boolean cancelled;

    public SchematicPlacementPlanEvent(Player player, SchematicPlacement placement) {
        this.player = player;
        this.placement = placement;
    }

    public Player player() {
        return player;
    }

    public SchematicPlacement placement() {
        return placement;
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
