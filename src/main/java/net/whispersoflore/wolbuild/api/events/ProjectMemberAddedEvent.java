package net.whispersoflore.wolbuild.api.events;

import net.whispersoflore.wolbuild.api.project.ProjectRole;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/** Project family (docs/api/Events.md). Fired after a membership row is durably added. */
public class ProjectMemberAddedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player actor;
    private final UUID projectId;
    private final UUID memberId;
    private final ProjectRole role;

    public ProjectMemberAddedEvent(Player actor, UUID projectId, UUID memberId, ProjectRole role) {
        this.actor = actor;
        this.projectId = projectId;
        this.memberId = memberId;
        this.role = role;
    }

    public Player actor() {
        return actor;
    }

    public UUID projectId() {
        return projectId;
    }

    public UUID memberId() {
        return memberId;
    }

    public ProjectRole role() {
        return role;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
