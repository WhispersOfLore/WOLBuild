package net.whispersoflore.wolbuild.api.events;

import java.util.UUID;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired after a menu has actually closed -- diagnostics only, never
 * authority. Carries the player id rather than a live {@code Player}: by
 * the time this fires the player may already be disconnecting.
 */
public class MenuCloseEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerId;
    private final String menuId;

    public MenuCloseEvent(UUID playerId, String menuId) {
        this.playerId = playerId;
        this.menuId = menuId;
    }

    public UUID playerId() {
        return playerId;
    }

    public String menuId() {
        return menuId;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
