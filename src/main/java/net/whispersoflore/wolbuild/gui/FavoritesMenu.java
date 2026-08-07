package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.List;

/**
 * Cross-catalog favorites view (docs/features/Favorites-System.md), reachable
 * from the Main Menu -- distinct from {@link AssetMenu}'s in-flow favoriting,
 * which only favorites assets. {@link FavoritesService} stores opaque
 * {@code (resourceType, resourceId)} pairs; this menu resolves a display
 * name by dispatching on the known resource types ("schematic", "asset")
 * through whichever service is present, falling back to the raw id if that
 * service is currently unavailable (e.g. WorldEdit down for schematics).
 * Clicking an entry un-favorites it -- the only single-click-appropriate
 * action available (see {@link SchematicMenu}'s javadoc on this framework's
 * lack of click-type information).
 * <p>
 * {@code schematics}/{@code assets} are nullable (Phase 10: {@code GuiModule}
 * only requires {@link FavoritesService} to register this menu at all --
 * they're optional display-name resolvers, not hard prerequisites, so this
 * menu stays available even when WorldEdit is down).
 */
public final class FavoritesMenu implements WolMenu {

    public static final String ID = "favorites";

    private static final int[] LIST_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17};
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final FavoritesService favorites;
    private final SchematicService schematics;
    private final AssetService assets;
    private final GuiManager gui;
    private final NotificationService notifications;

    /** {@code schematics}/{@code assets} may be {@code null} -- see class javadoc. */
    public FavoritesMenu(FavoritesService favorites, SchematicService schematics, AssetService assets,
                          GuiManager gui, NotificationService notifications) {
        this.favorites = favorites;
        this.schematics = schematics;
        this.assets = assets;
        this.gui = gui;
        this.notifications = notifications;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Favorites";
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
        List<FavoriteRecord> list = favorites.list(player.getUniqueId());
        for (int i = 0; i < LIST_SLOTS.length && i < list.size(); i++) {
            FavoriteRecord record = list.get(i);
            inventory.setItem(LIST_SLOTS[i], MainMenu.button(Material.NETHER_STAR, displayName(record), NamedTextColor.YELLOW,
                    record.resourceType() + " -- click to remove"));
        }
        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private String displayName(FavoriteRecord record) {
        return switch (record.resourceType()) {
            case "schematic" -> schematics != null
                    ? schematics.get(record.resourceId()).map(net.whispersoflore.wolbuild.api.schematic.SchematicRecord::name)
                            .orElse(record.resourceId().toString())
                    : record.resourceId().toString();
            case "asset" -> assets != null
                    ? assets.get(record.resourceId()).map(net.whispersoflore.wolbuild.api.asset.AssetRecord::name)
                            .orElse(record.resourceId().toString())
                    : record.resourceId().toString();
            default -> record.resourceId().toString();
        };
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        if (slot == SLOT_BACK) {
            gui.back(player);
            return;
        }
        if (slot == SLOT_CLOSE) {
            gui.closeMenu(player);
            return;
        }
        for (int i = 0; i < LIST_SLOTS.length; i++) {
            if (LIST_SLOTS[i] == slot) {
                List<FavoriteRecord> list = favorites.list(player.getUniqueId());
                if (i < list.size()) {
                    FavoriteRecord record = list.get(i);
                    favorites.remove(player.getUniqueId(), record.resourceType(), record.resourceId());
                    notifications.notify(player, Notification.of(NotificationSeverity.SUCCESS, "Removed from favorites."));
                    refresh(context, player);
                }
                return;
            }
        }
    }

    private void refresh(MenuContext context, Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() instanceof WolMenuHolder) {
            render(context, top, player);
        }
    }
}
