package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.builder.BuilderSession;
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

import java.util.Optional;

/**
 * The Selection screen (docs/features/WorldEdit-Tools.md "Selection GUI").
 * Position buttons act on the player's current location, matching the
 * existing "reasonable default, not a full targeting UX" tradeoff
 * {@code BuilderMenu} already makes for paste targets -- precise coordinate
 * entry needs free-text input, which no WOLBuild menu has yet. Set/Replace
 * don't execute here: they hand off to {@link PatternLibraryMenu} (and,
 * for Replace, {@link MaskMenu} first) via {@link ToolActionTracker}, which
 * is what actually calls {@link BuilderService#submitOperation}.
 */
public final class SelectionMenu implements WolMenu {

    public static final String ID = "selection";

    private static final int SLOT_POS1 = 10;
    private static final int SLOT_POS2 = 11;
    private static final int SLOT_CLEAR = 12;
    private static final int SLOT_INFO = 13;
    private static final int SLOT_SET = 15;
    private static final int SLOT_REPLACE = 16;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final BuilderService builder;
    private final GuiManager gui;
    private final NotificationService notifications;
    private final ToolActionTracker toolActions;

    public SelectionMenu(BuilderService builder, GuiManager gui, NotificationService notifications, ToolActionTracker toolActions) {
        this.builder = builder;
        this.gui = gui;
        this.notifications = notifications;
        this.toolActions = toolActions;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Selection";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.tools.use";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        Optional<BuilderSession> session = builder.activeSession(player.getUniqueId());
        RegionBounds selection = session.map(BuilderSession::selection).orElse(null);

        inventory.setItem(SLOT_POS1, MainMenu.button(Material.WOODEN_AXE, "Set Position 1 (here)", NamedTextColor.AQUA,
                "Uses your current block location"));
        inventory.setItem(SLOT_POS2, MainMenu.button(Material.WOODEN_AXE, "Set Position 2 (here)", NamedTextColor.AQUA,
                "Uses your current block location"));
        inventory.setItem(SLOT_CLEAR, MainMenu.button(Material.BARRIER, "Clear Selection", NamedTextColor.YELLOW, null));

        String infoLore = selection != null
                ? selection.width() + " x " + selection.height() + " x " + selection.length()
                        + " (" + selection.volume() + " blocks)"
                : "No selection tracked. Use Select in the Builder menu, or set positions here.";
        inventory.setItem(SLOT_INFO, MainMenu.button(Material.PAPER, "Selection Info", NamedTextColor.GRAY, infoLore));

        inventory.setItem(SLOT_SET, MainMenu.button(Material.LIME_CONCRETE, "Set", NamedTextColor.GREEN,
                "Fill the selection with a pattern"));
        inventory.setItem(SLOT_REPLACE, MainMenu.button(Material.ORANGE_CONCRETE, "Replace", NamedTextColor.GOLD,
                "Replace masked blocks with a pattern"));

        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_POS1 -> submit(context, player, BuilderOperationRequest.setPosition1(targetOf(player)));
            case SLOT_POS2 -> submit(context, player, BuilderOperationRequest.setPosition2(targetOf(player)));
            case SLOT_CLEAR -> submit(context, player, BuilderOperationRequest.clearSelection());
            case SLOT_SET -> {
                toolActions.set(player.getUniqueId(), new ToolActionTracker.PendingAction(BuilderOperationType.SET_BLOCKS, null));
                gui.openMenu(player, PatternLibraryMenu.ID, ID);
            }
            case SLOT_REPLACE -> gui.openMenu(player, MaskMenu.ID, ID);
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> {
                // info slot and unassigned slots: no action
            }
        }
    }

    private void submit(MenuContext context, Player player, BuilderOperationRequest request) {
        BuilderResult result = builder.submitOperation(player, request);
        NotificationSeverity severity = result.success() ? NotificationSeverity.SUCCESS : NotificationSeverity.WARNING;
        String message = result.success() ? result.reasonCode() : result.reasonCode() + ": " + result.message();
        notifications.notify(player, Notification.of(severity, message));
        refresh(context, player);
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
