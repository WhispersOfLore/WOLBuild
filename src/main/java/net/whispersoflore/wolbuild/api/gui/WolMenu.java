package net.whispersoflore.wolbuild.api.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * A single menu definition (ADR-003: "feature menus supply immutable view
 * models and action handlers with documented permissions"). Implementations
 * must not contain building logic -- only read state through
 * {@code BuilderService}/other services and submit requests through them,
 * never call WorldEdit or another provider directly.
 * <p>
 * Slot layout is a fixed convention per menu (not built from a runtime
 * click-handler map), matching {@link #handleClick}'s slot-based dispatch.
 */
public interface WolMenu {

    String id();

    String title();

    /** Inventory size; must be a multiple of 9. */
    int size();

    /** Base permission required just to open this menu -- rechecked on every click, not only at open. */
    String requiredPermission();

    /** Populates {@code inventory} for the given context/player. Safe to call again to refresh in place. */
    void render(MenuContext context, Inventory inventory, Player player);

    /** Dispatches whatever action {@code slot} represents. No-op for slots with no assigned action. */
    void handleClick(MenuContext context, int slot, Player player);
}
