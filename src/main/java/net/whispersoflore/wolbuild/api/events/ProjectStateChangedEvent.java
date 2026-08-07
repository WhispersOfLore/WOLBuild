package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Project family (docs/api/Events.md: "Carries immutable identifiers and
 * actor context"). Fired on creation today; reused for any future status
 * transition (e.g. archive) without a new event type.
 */
public class ProjectStateChangedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player actor;
    private final ProjectRecord project;

    public ProjectStateChangedEvent(Player actor, ProjectRecord project) {
        this.actor = actor;
        this.project = project;
    }

    public Player actor() {
        return actor;
    }

    public ProjectRecord project() {
        return project;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
