package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.integrations.WeGoHook;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * The permission-filtered WOLBuild command center (docs/ui/Main-Menu.md).
 * Only routes to menus that actually exist yet -- "Hidden modules produce
 * no dead entry": a slot is only shown when {@link MenuRegistry} actually
 * has that menu registered, which {@link GuiModule} only does when the
 * menu's backing service is present. The WeGo slot additionally checks
 * {@link IntegrationService} directly, not just service presence, since
 * {@code WeGoMappingService} is registered whenever LuckPerms is healthy
 * regardless of whether the WeGo plugin itself is installed (Phase 9
 * decision) -- "only show WeGo features when available" means the WeGo
 * plugin's own health, not the mapping service's.
 */
public final class MainMenu implements WolMenu {

    public static final String ID = "main";
    private static final int SLOT_BUILDER = 10;
    private static final int SLOT_SCHEMATICS = 11;
    private static final int SLOT_ASSETS = 12;
    private static final int SLOT_PROJECTS = 13;
    private static final int SLOT_FAVORITES = 14;
    private static final int SLOT_SETTINGS = 15;
    private static final int SLOT_WEGO = 16;
    private static final int SLOT_WORLDEDIT_TOOLS = 17;
    private static final int SLOT_CLOSE = 22;

    private final GuiManager gui;
    private final MenuRegistry registry;
    private final IntegrationService integrations;

    public MainMenu(GuiManager gui, MenuRegistry registry, IntegrationService integrations) {
        this.gui = gui;
        this.registry = registry;
        this.integrations = integrations;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "WOLBuild";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.use";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        if (registry.get(BuilderMenu.ID).isPresent()) {
            inventory.setItem(SLOT_BUILDER, button(Material.CRAFTING_TABLE, "Builder", NamedTextColor.AQUA,
                    "Enter the builder workspace"));
        }
        if (registry.get(SchematicMenu.ID).isPresent()) {
            inventory.setItem(SLOT_SCHEMATICS, button(Material.BRICKS, "Schematics", NamedTextColor.AQUA,
                    "Browse, save, and place schematics"));
        }
        if (registry.get(AssetMenu.ID).isPresent()) {
            inventory.setItem(SLOT_ASSETS, button(Material.CHEST, "Asset Library", NamedTextColor.AQUA,
                    "Browse the shared resource catalog"));
        }
        if (registry.get(ProjectMenu.ID).isPresent()) {
            inventory.setItem(SLOT_PROJECTS, button(Material.BOOK, "Projects", NamedTextColor.AQUA,
                    "View your projects and membership"));
        }
        if (registry.get(FavoritesMenu.ID).isPresent()) {
            inventory.setItem(SLOT_FAVORITES, button(Material.NETHER_STAR, "Favorites", NamedTextColor.YELLOW,
                    "Your favorited schematics and assets"));
        }
        inventory.setItem(SLOT_SETTINGS, button(Material.COMPARATOR, "Settings", NamedTextColor.GRAY,
                "Your WOLBuild permissions and status"));
        if (isWeGoAvailable()) {
            inventory.setItem(SLOT_WEGO, button(Material.ENDER_EYE, "WeGo", NamedTextColor.LIGHT_PURPLE,
                    "Optional ecosystem identity mapping"));
        }
        if (registry.get(WorldEditToolsMenu.ID).isPresent()) {
            inventory.setItem(SLOT_WORLDEDIT_TOOLS, button(Material.GOLDEN_AXE, "WorldEdit Tools", NamedTextColor.AQUA,
                    "Selection, patterns, and the wand"));
        }
        inventory.setItem(SLOT_CLOSE, button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private boolean isWeGoAvailable() {
        return registry.get(WeGoMenu.ID).isPresent()
                && integrations.status(WeGoHook.ID)
                        .map(status -> status.health() == IntegrationHealth.AVAILABLE)
                        .orElse(false);
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_BUILDER -> gui.openMenu(player, BuilderMenu.ID, ID);
            case SLOT_SCHEMATICS -> gui.openMenu(player, SchematicMenu.ID, ID);
            case SLOT_ASSETS -> gui.openMenu(player, AssetMenu.ID, ID);
            case SLOT_PROJECTS -> gui.openMenu(player, ProjectMenu.ID, ID);
            case SLOT_FAVORITES -> gui.openMenu(player, FavoritesMenu.ID, ID);
            case SLOT_SETTINGS -> gui.openMenu(player, SettingsMenu.ID, ID);
            case SLOT_WEGO -> gui.openMenu(player, WeGoMenu.ID, ID);
            case SLOT_WORLDEDIT_TOOLS -> gui.openMenu(player, WorldEditToolsMenu.ID, ID);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> {
                // no action assigned to this slot
            }
        }
    }

    static ItemStack button(Material material, String name, NamedTextColor color, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color));
        if (lore != null) {
            meta.lore(java.util.List.of(Component.text(lore, NamedTextColor.GRAY)));
        }
        item.setItemMeta(meta);
        return item;
    }
}
