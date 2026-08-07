package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetScope;
import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.catalog.Page;
import net.whispersoflore.wolbuild.api.catalog.RecentEntry;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.RecentsService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Browse/categorize/filter/favorite/recent workflow for {@link AssetService}
 * (docs/features/Asset-Library.md). "Categories" reuses the asset-type
 * examples already documented in docs/ROADMAP.md's legacy Phase 4 sketch
 * (structure/decoration/terrain/interior/redstone) rather than inventing a
 * new taxonomy or a real text-search box -- there is no chat/anvil
 * text-input mechanism anywhere in this GUI framework (same constraint
 * {@link SchematicMenu} documents for its Save button).
 * <p>
 * There is no click-type information in {@link WolMenu#handleClick} (no
 * left/right/shift distinction), so one slot can only ever do one thing:
 * clicking an asset while browsing favorites it (a lightweight "I like
 * this" action) and records it as recently used; the Recent tab is a
 * separate, read-only view. Un-favoriting happens from {@link FavoritesMenu},
 * which is cross-catalog and reachable from the Main Menu.
 */
public final class AssetMenu implements WolMenu {

    public static final String ID = "asset";

    private static final int PAGE_SIZE = 16;
    private static final int[] LIST_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 9, 10, 11, 12, 13, 14, 15, 16};
    private static final int SLOT_MODE = 8;
    private static final int SLOT_CATEGORY = 17;
    private static final int SLOT_SCOPE = 18;
    private static final int SLOT_PREV = 19;
    private static final int SLOT_NEXT = 20;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private static final String[] CATEGORIES = {null, "structure", "decoration", "terrain", "interior", "redstone"};
    private static final AssetScope[] SCOPES = {null, AssetScope.PERSONAL, AssetScope.SERVER};

    private final AssetService assets;
    private final FavoritesService favorites;
    private final RecentsService recents;
    private final GuiManager gui;
    private final NotificationService notifications;

    private final Map<UUID, Boolean> recentModeByPlayer = new HashMap<>();
    private final Map<UUID, Integer> categoryIndexByPlayer = new HashMap<>();
    private final Map<UUID, Integer> scopeIndexByPlayer = new HashMap<>();
    private final Map<UUID, Integer> pageByPlayer = new HashMap<>();

    public AssetMenu(AssetService assets, FavoritesService favorites, RecentsService recents,
                      GuiManager gui, NotificationService notifications) {
        this.assets = assets;
        this.favorites = favorites;
        this.recents = recents;
        this.gui = gui;
        this.notifications = notifications;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Asset Library";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.assets.view";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        boolean recentMode = recentModeByPlayer.getOrDefault(player.getUniqueId(), false);
        inventory.setItem(SLOT_MODE, MainMenu.button(Material.CLOCK, recentMode ? "Mode: Recent" : "Mode: Browse",
                NamedTextColor.GOLD, "Click to switch"));

        if (recentMode) {
            renderRecent(inventory, player);
        } else {
            renderBrowse(inventory, player);
        }

        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private void renderBrowse(Inventory inventory, Player player) {
        String category = CATEGORIES[categoryIndexByPlayer.getOrDefault(player.getUniqueId(), 0)];
        AssetScope scope = SCOPES[scopeIndexByPlayer.getOrDefault(player.getUniqueId(), 0)];
        int page = pageByPlayer.getOrDefault(player.getUniqueId(), 0);

        AssetQuery query = new AssetQuery(category, List.of(), scope, null, null);
        Page<AssetRecord> results = assets.search(query, page, PAGE_SIZE);
        List<AssetRecord> items = results.items();
        for (int i = 0; i < LIST_SLOTS.length && i < items.size(); i++) {
            AssetRecord record = items.get(i);
            inventory.setItem(LIST_SLOTS[i], MainMenu.button(Material.CHEST, record.name(), NamedTextColor.AQUA,
                    "Type: " + record.type() + " -- click to favorite"));
        }

        inventory.setItem(SLOT_CATEGORY, MainMenu.button(Material.HOPPER, "Category: " + (category != null ? category : "All"),
                NamedTextColor.YELLOW, "Click to cycle"));
        inventory.setItem(SLOT_SCOPE, MainMenu.button(Material.ITEM_FRAME, "Scope: " + (scope != null ? scope.name() : "All"),
                NamedTextColor.YELLOW, "Click to cycle"));
        inventory.setItem(SLOT_PREV, MainMenu.button(Material.ARROW, "Prev Page", NamedTextColor.GRAY, "Page " + (page + 1)));
        inventory.setItem(SLOT_NEXT, MainMenu.button(Material.ARROW, "Next Page", NamedTextColor.GRAY,
                results.hasNext() ? "More results available" : "No more results"));
    }

    private void renderRecent(Inventory inventory, Player player) {
        List<RecentEntry> entries = recents.list(player.getUniqueId(), LIST_SLOTS.length);
        List<RecentEntry> assetEntries = entries.stream().filter(entry -> entry.resourceType().equals("asset")).toList();
        for (int i = 0; i < LIST_SLOTS.length && i < assetEntries.size(); i++) {
            UUID assetId = assetEntries.get(i).resourceId();
            Optional<AssetRecord> record = assets.get(assetId);
            String name = record.map(AssetRecord::name).orElse(assetId.toString());
            inventory.setItem(LIST_SLOTS[i], MainMenu.button(Material.CHEST, name, NamedTextColor.AQUA, "Recently used"));
        }
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_MODE -> {
                boolean current = recentModeByPlayer.getOrDefault(player.getUniqueId(), false);
                recentModeByPlayer.put(player.getUniqueId(), !current);
                refresh(context, player);
            }
            case SLOT_CATEGORY -> {
                if (!recentModeByPlayer.getOrDefault(player.getUniqueId(), false)) {
                    int next = (categoryIndexByPlayer.getOrDefault(player.getUniqueId(), 0) + 1) % CATEGORIES.length;
                    categoryIndexByPlayer.put(player.getUniqueId(), next);
                    pageByPlayer.put(player.getUniqueId(), 0);
                    refresh(context, player);
                }
            }
            case SLOT_SCOPE -> {
                if (!recentModeByPlayer.getOrDefault(player.getUniqueId(), false)) {
                    int next = (scopeIndexByPlayer.getOrDefault(player.getUniqueId(), 0) + 1) % SCOPES.length;
                    scopeIndexByPlayer.put(player.getUniqueId(), next);
                    pageByPlayer.put(player.getUniqueId(), 0);
                    refresh(context, player);
                }
            }
            case SLOT_PREV -> {
                int page = pageByPlayer.getOrDefault(player.getUniqueId(), 0);
                if (page > 0) {
                    pageByPlayer.put(player.getUniqueId(), page - 1);
                    refresh(context, player);
                }
            }
            case SLOT_NEXT -> {
                pageByPlayer.merge(player.getUniqueId(), 1, Integer::sum);
                refresh(context, player);
            }
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> handleItemClick(context, slot, player);
        }
    }

    private void handleItemClick(MenuContext context, int slot, Player player) {
        int index = indexOf(slot);
        if (index < 0) {
            return;
        }
        boolean recentMode = recentModeByPlayer.getOrDefault(player.getUniqueId(), false);
        if (recentMode) {
            List<RecentEntry> assetEntries = recents.list(player.getUniqueId(), LIST_SLOTS.length).stream()
                    .filter(entry -> entry.resourceType().equals("asset")).toList();
            if (index < assetEntries.size()) {
                recents.record(player.getUniqueId(), "asset", assetEntries.get(index).resourceId());
                notifications.notify(player, Notification.of(NotificationSeverity.SUCCESS, "Marked as recently used."));
            }
            return;
        }

        String category = CATEGORIES[categoryIndexByPlayer.getOrDefault(player.getUniqueId(), 0)];
        AssetScope scope = SCOPES[scopeIndexByPlayer.getOrDefault(player.getUniqueId(), 0)];
        int page = pageByPlayer.getOrDefault(player.getUniqueId(), 0);
        List<AssetRecord> items = assets.search(new AssetQuery(category, List.of(), scope, null, null), page, PAGE_SIZE).items();
        if (index < items.size()) {
            AssetRecord record = items.get(index);
            favorites.add(player.getUniqueId(), "asset", record.id());
            recents.record(player.getUniqueId(), "asset", record.id());
            notifications.notify(player, Notification.of(NotificationSeverity.SUCCESS, "Favorited " + record.name() + "."));
        }
    }

    private static int indexOf(int slot) {
        for (int i = 0; i < LIST_SLOTS.length; i++) {
            if (LIST_SLOTS[i] == slot) {
                return i;
            }
        }
        return -1;
    }

    private void refresh(MenuContext context, Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() instanceof WolMenuHolder) {
            render(context, top, player);
        }
    }
}
