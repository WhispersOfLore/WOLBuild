package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * The WorldEdit Tools command-center entry point (docs/features/WorldEdit-Tools.md
 * "WorldEdit Tools"). Deliberately a thin router to category screens -- new
 * tool categories are added here as a slot plus a menu, never by rewriting
 * this class's structure, matching the {@code BuildTool} extensibility goal
 * (docs/PRODUCT_REQUIREMENTS.md item 16) without introducing a runtime
 * plugin/registry framework this phase doesn't need yet.
 */
public final class WorldEditToolsMenu implements WolMenu {

    public static final String ID = "worldedit-tools";

    private static final int SLOT_SELECTION = 10;
    private static final int SLOT_PATTERNS = 12;
    private static final int SLOT_WAND = 14;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final GuiManager gui;
    private final MenuRegistry registry;

    public WorldEditToolsMenu(GuiManager gui, MenuRegistry registry) {
        this.gui = gui;
        this.registry = registry;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "WorldEdit Tools";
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
        inventory.setItem(SLOT_SELECTION, MainMenu.button(Material.WOODEN_AXE, "Selection", NamedTextColor.AQUA,
                "Positions, clear, set, and replace"));
        if (registry.get(PatternLibraryMenu.ID).isPresent()) {
            inventory.setItem(SLOT_PATTERNS, MainMenu.button(Material.BRICKS, "Patterns", NamedTextColor.AQUA,
                    "Browse and manage the pattern library"));
        }
        if (registry.get(WandMenu.ID).isPresent()) {
            inventory.setItem(SLOT_WAND, MainMenu.button(Material.STICK, "Wand", NamedTextColor.AQUA,
                    "Configure the selection wand"));
        }
        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_SELECTION -> gui.openMenu(player, SelectionMenu.ID, ID);
            case SLOT_PATTERNS -> gui.openMenu(player, PatternLibraryMenu.ID, ID);
            case SLOT_WAND -> gui.openMenu(player, WandMenu.ID, ID);
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> {
                // unassigned slot: no action
            }
        }
    }
}
