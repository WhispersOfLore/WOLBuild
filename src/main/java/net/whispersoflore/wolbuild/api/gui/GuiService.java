package net.whispersoflore.wolbuild.api.gui;

import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

/**
 * WOLBuild's sole entry point for opening/navigating menus (ADR-003). GUI
 * consumers (commands, future modules) call this instead of building
 * Bukkit inventories themselves.
 */
public interface GuiService {

    void openMenu(Player player, String menuId);

    /** Opens {@code menuId} and records {@code returnRoute} so {@link #back} can navigate to it. */
    void openMenu(Player player, String menuId, String returnRoute);

    void closeMenu(Player player);

    /** Navigates to the current context's return route, or closes if there isn't one. */
    void back(Player player);

    Optional<MenuContext> activeContext(UUID playerId);
}
