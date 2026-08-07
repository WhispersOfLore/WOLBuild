package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.schematic.SchematicPlacement;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Placement family (docs/api/Events.md: "committed event is post-action").
 * Fired only after the world has actually been mutated; observational, no
 * rollback implied.
 */
public class SchematicPlacementCommittedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final SchematicPlacement placement;
    private final long affectedBlocks;

    public SchematicPlacementCommittedEvent(Player player, SchematicPlacement placement, long affectedBlocks) {
        this.player = player;
        this.placement = placement;
        this.affectedBlocks = affectedBlocks;
    }

    public Player player() {
        return player;
    }

    public SchematicPlacement placement() {
        return placement;
    }

    public long affectedBlocks() {
        return affectedBlocks;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
