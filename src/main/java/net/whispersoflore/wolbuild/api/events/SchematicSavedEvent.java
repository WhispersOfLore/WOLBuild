package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Resource family (docs/api/Events.md: "Fires after durable completion").
 * Fired only once the schematic's payload and metadata are both durably
 * written -- never on a staged/partial save.
 */
public class SchematicSavedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final SchematicRecord record;

    public SchematicSavedEvent(Player player, SchematicRecord record) {
        this.player = player;
        this.record = record;
    }

    public Player player() {
        return player;
    }

    public SchematicRecord record() {
        return record;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
