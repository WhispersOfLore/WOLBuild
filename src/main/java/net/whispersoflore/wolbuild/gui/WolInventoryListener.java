package net.whispersoflore.wolbuild.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

/**
 * Thin Bukkit-event-to-{@link GuiManager} adapter -- deliberately has no
 * decision logic of its own beyond "is this a WOLBuild menu" and "cancel
 * the click" (WOLBuild menus are view-only; players never move items
 * into/out of them). Real click/close handling lives in {@link GuiManager},
 * which is unit-testable without constructing real Bukkit events.
 */
public final class WolInventoryListener implements Listener {

    private final GuiManager guiManager;

    public WolInventoryListener(GuiManager guiManager) {
        this.guiManager = guiManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (!(holder instanceof WolMenuHolder)) {
            return;
        }
        // Cancel unconditionally, including clicks in the player's own
        // inventory while a WOLBuild menu is open (getTopInventory, not
        // getInventory, is what identifies "a WOLBuild menu is open" here).
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        guiManager.handleClick(player, event.getRawSlot());
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof WolMenuHolder)) {
            return;
        }
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        guiManager.handleClose(player);
    }
}
