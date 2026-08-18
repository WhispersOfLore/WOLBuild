package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Curated mask picker for the Replace workflow (docs/features/WorldEdit-Tools.md
 * "Mask System"). Only a small fixed set of common WorldEdit mask presets --
 * arbitrary custom mask text needs free-text input, which no WOLBuild menu
 * has yet (same limitation {@link PatternLibraryMenu}/{@code SchematicMenu}
 * already document); power users can pass any mask WorldEdit supports via
 * {@code /wolbuild tools replace <mask> <pattern>}.
 */
public final class MaskMenu implements WolMenu {

    public static final String ID = "mask";

    private static final int SLOT_AIR = 11;
    private static final int SLOT_SOLID = 13;
    private static final int SLOT_LIQUID = 15;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final GuiManager gui;
    private final ToolActionTracker toolActions;

    public MaskMenu(GuiManager gui, ToolActionTracker toolActions) {
        this.gui = gui;
        this.toolActions = toolActions;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Choose a Mask";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.tools.replace";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        inventory.setItem(SLOT_AIR, MainMenu.button(Material.GLASS, "Air", NamedTextColor.AQUA, "Only replace air blocks"));
        inventory.setItem(SLOT_SOLID, MainMenu.button(Material.STONE, "Solid", NamedTextColor.GRAY, "Only replace solid blocks"));
        inventory.setItem(SLOT_LIQUID, MainMenu.button(Material.WATER_BUCKET, "Liquid", NamedTextColor.BLUE, "Only replace water/lava"));
        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        String mask = switch (slot) {
            case SLOT_AIR -> "air";
            case SLOT_SOLID -> "#solid";
            case SLOT_LIQUID -> "#liquid";
            default -> null;
        };
        if (mask != null) {
            toolActions.set(player.getUniqueId(), new ToolActionTracker.PendingAction(BuilderOperationType.REPLACE_BLOCKS, mask));
            gui.openMenu(player, PatternLibraryMenu.ID, SelectionMenu.ID);
            return;
        }
        switch (slot) {
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> {
                // unassigned slot: no action
            }
        }
    }
}
