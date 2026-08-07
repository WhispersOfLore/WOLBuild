package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.builder.BuilderSession;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Optional;

/**
 * The in-session builder workspace (docs/ui/Builder-GUI.md). Every button
 * is a thin call into {@link BuilderService} -- this class holds no
 * building logic and never touches WorldEdit itself, matching Phase 5's
 * architecture rules. Tool state is a placeholder display only (the full
 * tool system is a later phase); paste always targets the player's current
 * location since there's no in-GUI target picker yet.
 */
public final class BuilderMenu implements WolMenu {

    public static final String ID = "builder";

    private static final int SLOT_SESSION = 10;
    private static final int SLOT_TOOL = 11;
    private static final int SLOT_SELECT = 12;
    private static final int SLOT_COPY = 13;
    private static final int SLOT_PASTE = 14;
    private static final int SLOT_UNDO = 15;
    private static final int SLOT_REDO = 16;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final BuilderService builder;
    private final GuiManager gui;
    private final NotificationService notifications;

    public BuilderMenu(BuilderService builder, GuiManager gui, NotificationService notifications) {
        this.builder = builder;
        this.gui = gui;
        this.notifications = notifications;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Builder";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.builder.mode";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        Optional<BuilderSession> session = builder.activeSession(player.getUniqueId());

        if (session.isPresent()) {
            inventory.setItem(SLOT_SESSION, MainMenu.button(Material.REDSTONE_BLOCK, "End Session", NamedTextColor.RED,
                    "Session active since " + session.get().startedAt()));
            String tool = session.get().activeTool();
            inventory.setItem(SLOT_TOOL, MainMenu.button(Material.STICK, "Tool: " + (tool != null ? tool : "none"),
                    NamedTextColor.GRAY, "Full tool system arrives in a later phase"));
            RegionBounds selection = session.get().selection();
            String selectionLore = selection != null
                    ? selection.width() + "x" + selection.height() + "x" + selection.length() + " blocks"
                    : "No selection tracked yet";
            inventory.setItem(SLOT_SELECT, MainMenu.button(Material.WOODEN_AXE, "Select", NamedTextColor.AQUA, selectionLore));
            inventory.setItem(SLOT_COPY, MainMenu.button(Material.PAPER, "Copy", NamedTextColor.AQUA, "Copy selection to clipboard"));
            inventory.setItem(SLOT_PASTE, MainMenu.button(Material.EMERALD, "Paste Request", NamedTextColor.AQUA,
                    "Prepares a paste at your location for confirmation"));
            inventory.setItem(SLOT_UNDO, MainMenu.button(Material.RED_DYE, "Undo", NamedTextColor.YELLOW, null));
            inventory.setItem(SLOT_REDO, MainMenu.button(Material.LIME_DYE, "Redo", NamedTextColor.YELLOW, null));
        } else {
            inventory.setItem(SLOT_SESSION, MainMenu.button(Material.EMERALD_BLOCK, "Start Session", NamedTextColor.GREEN, null));
        }

        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_SESSION -> toggleSession(context, player);
            case SLOT_SELECT -> submit(context, player, BuilderOperationRequest.select());
            case SLOT_COPY -> submit(context, player, BuilderOperationRequest.copy());
            case SLOT_PASTE -> submit(context, player, BuilderOperationRequest.pasteRequest(targetOf(player)));
            case SLOT_UNDO -> submit(context, player, BuilderOperationRequest.undo());
            case SLOT_REDO -> submit(context, player, BuilderOperationRequest.redo());
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> {
                // tool placeholder and unassigned slots: no action
            }
        }
    }

    private void toggleSession(MenuContext context, Player player) {
        boolean active = builder.activeSession(player.getUniqueId()).isPresent();
        BuilderResult result = active
                ? builder.endSession(player.getUniqueId(), BuilderSessionEndReason.PLAYER_REQUEST)
                : builder.startSession(player);
        report(player, result);
        refresh(context, player);
    }

    private void submit(MenuContext context, Player player, BuilderOperationRequest request) {
        BuilderResult result = builder.submitOperation(player, request);
        report(player, result);
        refresh(context, player);
    }

    private void report(Player player, BuilderResult result) {
        NotificationSeverity severity = result.success() ? NotificationSeverity.SUCCESS : NotificationSeverity.WARNING;
        String message = result.success() ? result.reasonCode() : result.reasonCode() + ": " + result.message();
        notifications.notify(player, Notification.of(severity, message));
    }

    private void refresh(MenuContext context, Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() instanceof WolMenuHolder) {
            render(context, top, player);
        }
    }

    private static BlockPosition targetOf(Player player) {
        Location location = player.getLocation();
        return new BlockPosition(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
}
