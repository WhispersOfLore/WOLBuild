package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.schematic.CommitPlacementResult;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SchematicPlacement;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Browse/save/load/confirm workflow for {@link SchematicService}
 * (docs/features/Schematic-Library.md). This menu holds no placement
 * logic itself -- {@link SchematicService#load} already produces the
 * validated {@link SchematicPlacement} ("plan") this class calls the
 * "preview" screen; confirming or cancelling delegates straight back to
 * the service, matching ADR-005's rule that no destructive placement
 * happens without confirmation.
 * <p>
 * There is no free-text input mechanism anywhere in this GUI framework
 * (no anvil/chat-capture precedent from any earlier phase), so "Save"
 * here uses a timestamped default name -- the same "reasonable default,
 * not a full targeting UX" tradeoff {@code BuilderMenu} already makes for
 * paste targets. Players who want a custom name use {@code /schematic
 * save <name>}.
 */
public final class SchematicMenu implements WolMenu {

    public static final String ID = "schematic";

    private static final int SLOT_SAVE = 8;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;
    private static final int[] LIST_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 9, 10, 11, 12, 13, 14, 15, 16, 17};

    private static final int SLOT_PREVIEW_INFO = 4;
    private static final int SLOT_CONFIRM = 11;
    private static final int SLOT_CANCEL = 15;

    private final SchematicService schematics;
    private final GuiManager gui;
    private final NotificationService notifications;
    private final Map<UUID, SchematicPlacement> pendingByPlayer = new HashMap<>();

    public SchematicMenu(SchematicService schematics, GuiManager gui, NotificationService notifications) {
        this.schematics = schematics;
        this.gui = gui;
        this.notifications = notifications;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Schematics";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.schematics.view";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        SchematicPlacement pending = pendingByPlayer.get(player.getUniqueId());
        if (pending != null) {
            renderPreview(inventory, pending);
        } else {
            renderBrowse(inventory, player);
        }
        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private void renderBrowse(Inventory inventory, Player player) {
        List<SchematicRecord> owned = schematics.listByOwner(player.getUniqueId());
        for (int i = 0; i < LIST_SLOTS.length && i < owned.size(); i++) {
            SchematicRecord record = owned.get(i);
            inventory.setItem(LIST_SLOTS[i], MainMenu.button(Material.BRICKS, record.name(), NamedTextColor.AQUA,
                    record.dimensions().width() + "x" + record.dimensions().height() + "x" + record.dimensions().length()
                            + " -- click to prepare a placement here"));
        }
        inventory.setItem(SLOT_SAVE, MainMenu.button(Material.EMERALD, "Save Current Selection", NamedTextColor.GREEN,
                "Saves with a generated name; use /schematic save <name> to choose one"));
    }

    private void renderPreview(Inventory inventory, SchematicPlacement pending) {
        inventory.setItem(SLOT_PREVIEW_INFO, MainMenu.button(Material.PAPER, "Prepared Placement", NamedTextColor.AQUA,
                pending.dimensions().width() + "x" + pending.dimensions().height() + "x" + pending.dimensions().length()
                        + " at " + pending.target().x() + "," + pending.target().y() + "," + pending.target().z()));
        inventory.setItem(SLOT_CONFIRM, MainMenu.button(Material.LIME_WOOL, "Confirm", NamedTextColor.GREEN,
                "Places the schematic now"));
        inventory.setItem(SLOT_CANCEL, MainMenu.button(Material.RED_WOOL, "Cancel", NamedTextColor.RED,
                "Discards this prepared placement"));
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        if (pendingByPlayer.containsKey(player.getUniqueId())) {
            handlePreviewClick(context, slot, player);
            return;
        }
        handleBrowseClick(context, slot, player);
    }

    private void handleBrowseClick(MenuContext context, int slot, Player player) {
        if (slot == SLOT_BACK) {
            gui.back(player);
            return;
        }
        if (slot == SLOT_CLOSE) {
            gui.closeMenu(player);
            return;
        }
        if (slot == SLOT_SAVE) {
            saveCurrentSelection(player);
            refresh(context, player);
            return;
        }
        for (int i = 0; i < LIST_SLOTS.length; i++) {
            if (LIST_SLOTS[i] == slot) {
                List<SchematicRecord> owned = schematics.listByOwner(player.getUniqueId());
                if (i < owned.size()) {
                    prepareLoad(player, owned.get(i));
                    refresh(context, player);
                }
                return;
            }
        }
    }

    private void handlePreviewClick(MenuContext context, int slot, Player player) {
        SchematicPlacement pending = pendingByPlayer.get(player.getUniqueId());
        switch (slot) {
            case SLOT_CONFIRM -> {
                CommitPlacementResult result = schematics.confirm(player, pending.placementId());
                pendingByPlayer.remove(player.getUniqueId());
                notify(player, result.success(), result.success()
                        ? "Placement committed (" + result.affectedBlocks() + " blocks)."
                        : result.reasonCode() + ": " + result.message());
                refresh(context, player);
            }
            case SLOT_CANCEL -> {
                schematics.cancel(pending.placementId());
                pendingByPlayer.remove(player.getUniqueId());
                notifications.notify(player, Notification.of(NotificationSeverity.WARNING, "Placement cancelled."));
                refresh(context, player);
            }
            case SLOT_BACK -> {
                pendingByPlayer.remove(player.getUniqueId());
                gui.back(player);
            }
            case SLOT_CLOSE -> {
                pendingByPlayer.remove(player.getUniqueId());
                gui.closeMenu(player);
            }
            default -> {
                // preview info slot and unassigned slots: no action
            }
        }
    }

    private void saveCurrentSelection(Player player) {
        String name = "schematic-" + System.currentTimeMillis();
        SaveSchematicResult result = schematics.save(player, new SaveSchematicRequest(name, SchematicScope.PERSONAL, List.of(), null));
        notify(player, result.success(), result.success()
                ? "Saved as " + name + "."
                : result.reasonCode() + ": " + result.message());
    }

    private void prepareLoad(Player player, SchematicRecord record) {
        LoadSchematicResult result = schematics.load(player, new LoadSchematicRequest(record.id(), targetOf(player)));
        if (result.success()) {
            pendingByPlayer.put(player.getUniqueId(), result.placement());
        } else {
            notify(player, false, result.reasonCode() + ": " + result.message());
        }
    }

    private void notify(Player player, boolean success, String message) {
        notifications.notify(player, Notification.of(success ? NotificationSeverity.SUCCESS : NotificationSeverity.WARNING, message));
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
