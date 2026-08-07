package net.whispersoflore.wolbuild.api.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired after a menu has actually opened -- diagnostics only, never
 * authority (docs/ui/Builder-GUI.md: "Emit UI-opened/closed only for
 * diagnostics, never as authority").
 */
public class MenuOpenEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final String menuId;

    public MenuOpenEvent(Player player, String menuId) {
        this.player = player;
        this.menuId = menuId;
    }

    public Player player() {
        return player;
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
