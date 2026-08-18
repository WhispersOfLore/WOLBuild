package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import net.whispersoflore.wolbuild.api.pattern.PatternService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The Pattern Library (docs/features/WorldEdit-Tools.md "Pattern Library").
 * Two modes, both driven by {@link ToolActionTracker}: with a pending
 * action queued (arrived from {@link SelectionMenu}'s Set button or
 * {@link MaskMenu}), clicking a pattern immediately applies it via
 * {@link BuilderService#submitOperation} and returns to the Selection
 * screen; otherwise this is a plain browse/manage screen (select, then
 * Duplicate/Delete). Up to 27 patterns are shown without pagination --
 * a documented limit for this phase, see docs/features/WorldEdit-Tools.md.
 */
public final class PatternLibraryMenu implements WolMenu {

    public static final String ID = "patterns";

    private static final int[] LIST_SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26
    };
    private static final int SLOT_SELECTED_INFO = 36;
    private static final int SLOT_DUPLICATE = 38;
    private static final int SLOT_DELETE = 40;
    private static final int SLOT_BACK = 42;
    private static final int SLOT_CLOSE = 44;

    private final PatternService patterns;
    private final BuilderService builder;
    private final AuthorizationService authorization;
    private final GuiManager gui;
    private final NotificationService notifications;
    private final ToolActionTracker toolActions;
    private final Map<UUID, UUID> selectedByPlayer = new HashMap<>();

    public PatternLibraryMenu(PatternService patterns, BuilderService builder, AuthorizationService authorization,
                               GuiManager gui, NotificationService notifications, ToolActionTracker toolActions) {
        this.patterns = patterns;
        this.builder = builder;
        this.authorization = authorization;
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
        return "Pattern Library";
    }

    @Override
    public int size() {
        return 45;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.patterns.view";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        List<PatternRecord> records = patterns.list();
        for (int i = 0; i < LIST_SLOTS.length && i < records.size(); i++) {
            inventory.setItem(LIST_SLOTS[i], patternButton(records.get(i), player));
        }

        boolean applyMode = toolActions.get(player.getUniqueId()).isPresent();
        UUID selectedId = selectedByPlayer.get(player.getUniqueId());
        String selectedName = records.stream().filter(r -> r.id().equals(selectedId)).findFirst()
                .map(PatternRecord::name).orElse(null);

        String infoLore = applyMode
                ? "Click a pattern to apply it to your selection"
                : selectedName != null ? "Selected: " + selectedName : "Click a pattern to select it";
        inventory.setItem(SLOT_SELECTED_INFO, MainMenu.button(Material.PAPER, "Pattern", NamedTextColor.GRAY, infoLore));

        if (!applyMode) {
            inventory.setItem(SLOT_DUPLICATE, MainMenu.button(Material.PAPER, "Duplicate", NamedTextColor.YELLOW,
                    selectedName != null ? "Duplicate " + selectedName : "Select a pattern first"));
            inventory.setItem(SLOT_DELETE, MainMenu.button(Material.BARRIER, "Delete", NamedTextColor.RED,
                    selectedName != null ? "Delete " + selectedName : "Select a pattern first"));
        }

        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private org.bukkit.inventory.ItemStack patternButton(PatternRecord record, Player player) {
        Material icon = iconFor(record);
        StringBuilder composition = new StringBuilder();
        for (PatternBlock block : record.blocks()) {
            if (composition.length() > 0) {
                composition.append(", ");
            }
            composition.append(formatWeight(block.weight())).append("% ").append(block.blockId());
        }
        boolean selected = record.id().equals(selectedByPlayer.get(player.getUniqueId()));
        String lore = "[" + record.category() + "] " + composition + (selected ? " (selected)" : "");
        return MainMenu.button(icon, record.name(), selected ? NamedTextColor.GREEN : NamedTextColor.AQUA, lore);
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        List<PatternRecord> records = patterns.list();
        for (int i = 0; i < LIST_SLOTS.length; i++) {
            if (LIST_SLOTS[i] == slot) {
                if (i < records.size()) {
                    onPatternClicked(context, player, records.get(i));
                }
                return;
            }
        }
        switch (slot) {
            case SLOT_DUPLICATE -> duplicateSelected(context, player);
            case SLOT_DELETE -> deleteSelected(context, player);
            case SLOT_BACK -> {
                cleanup(player);
                gui.back(player);
            }
            case SLOT_CLOSE -> {
                cleanup(player);
                gui.closeMenu(player);
            }
            default -> {
                // info slot and unassigned slots: no action
            }
        }
    }

    private void onPatternClicked(MenuContext context, Player player, PatternRecord record) {
        Optional<ToolActionTracker.PendingAction> pending = toolActions.get(player.getUniqueId());
        if (pending.isEmpty()) {
            selectedByPlayer.put(player.getUniqueId(), record.id());
            refresh(context, player);
            return;
        }
        applyPattern(player, record, pending.get());
    }

    private void applyPattern(Player player, PatternRecord record, ToolActionTracker.PendingAction pending) {
        if (builder == null) {
            notify(player, false, "no-builder-service", "WorldEdit tools are unavailable.");
            return;
        }
        Optional<String> input = patterns.asWorldEditInput(record.id());
        if (input.isEmpty()) {
            notify(player, false, "empty-pattern", "This pattern has no blocks.");
            return;
        }
        BuilderOperationRequest request = pending.type() == BuilderOperationType.REPLACE_BLOCKS
                ? BuilderOperationRequest.replaceBlocks(pending.mask(), input.get())
                : BuilderOperationRequest.setBlocks(input.get());
        BuilderResult result = builder.submitOperation(player, request);
        notify(player, result.success(), result.reasonCode(), result.message());
        toolActions.clear(player.getUniqueId());
        gui.openMenu(player, SelectionMenu.ID);
    }

    private void duplicateSelected(MenuContext context, Player player) {
        if (!authorize(player, "wolbuild.patterns.manage")) {
            return;
        }
        UUID selectedId = selectedByPlayer.get(player.getUniqueId());
        if (selectedId == null) {
            return;
        }
        patterns.get(selectedId).ifPresent(record -> {
            Optional<PatternRecord> copy = patterns.duplicate(selectedId, record.name() + " Copy");
            notify(player, copy.isPresent(), copy.isPresent() ? "duplicated" : "duplicate-failed", null);
            refresh(context, player);
        });
    }

    private void deleteSelected(MenuContext context, Player player) {
        if (!authorize(player, "wolbuild.patterns.manage")) {
            return;
        }
        UUID selectedId = selectedByPlayer.get(player.getUniqueId());
        if (selectedId == null) {
            return;
        }
        boolean deleted = patterns.delete(selectedId);
        if (deleted) {
            selectedByPlayer.remove(player.getUniqueId());
        }
        notify(player, deleted, deleted ? "deleted" : "delete-failed", null);
        refresh(context, player);
    }

    private boolean authorize(Player player, String permission) {
        AuthorizationDecision decision = authorization.authorize(new AuthorizationRequest(player.getUniqueId(), permission));
        if (!decision.allowed()) {
            notify(player, false, decision.reasonCode(), decision.message());
        }
        return decision.allowed();
    }

    private void cleanup(Player player) {
        selectedByPlayer.remove(player.getUniqueId());
    }

    private void notify(Player player, boolean success, String reasonCode, String message) {
        NotificationSeverity severity = success ? NotificationSeverity.SUCCESS : NotificationSeverity.WARNING;
        String text = message != null ? reasonCode + ": " + message : reasonCode;
        notifications.notify(player, Notification.of(severity, text));
    }

    private void refresh(MenuContext context, Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() instanceof WolMenuHolder) {
            render(context, top, player);
        }
    }

    private static Material iconFor(PatternRecord record) {
        if (record.blocks().isEmpty()) {
            return Material.PAPER;
        }
        Material match = Material.matchMaterial(record.blocks().get(0).blockId());
        return match != null ? match : Material.PAPER;
    }

    private static String formatWeight(double weight) {
        return weight == Math.floor(weight) ? String.valueOf((long) weight) : String.valueOf(weight);
    }
}
