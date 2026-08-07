package net.whispersoflore.wolbuild.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

/**
 * Identifies a Bukkit inventory as WOLBuild's own, so {@code WolInventoryListener}
 * can distinguish our menus from vanilla/other-plugin inventories cheaply
 * via {@code instanceof}, and so clicks can be cancelled/routed without
 * tracking inventories by identity elsewhere.
 */
public final class WolMenuHolder implements InventoryHolder {

    private final UUID playerId;
    private final String menuId;
    private Inventory inventory;

    public WolMenuHolder(UUID playerId, String menuId) {
        this.playerId = playerId;
        this.menuId = menuId;
    }

    public UUID playerId() {
        return playerId;
    }

    public String menuId() {
        return menuId;
    }

    /** Set once, immediately after {@code Server.createInventory(this, ...)} returns. */
    void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
