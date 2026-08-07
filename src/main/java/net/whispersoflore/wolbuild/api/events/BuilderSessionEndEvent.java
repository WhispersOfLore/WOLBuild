package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * Fired after a builder session has actually ended -- observational only,
 * cannot roll back the end (docs/api/Events.md: "post-action events are
 * observational and cannot roll back work").
 */
public class BuilderSessionEndEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID actorId;
    private final BuilderSessionEndReason reason;

    public BuilderSessionEndEvent(UUID actorId, BuilderSessionEndReason reason) {
        this.actorId = actorId;
        this.reason = reason;
    }

    public UUID actorId() {
        return actorId;
    }

    public BuilderSessionEndReason reason() {
        return reason;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
