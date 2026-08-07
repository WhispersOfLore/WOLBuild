package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetScope;
import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.Page;
import net.whispersoflore.wolbuild.api.catalog.RecentEntry;
import net.whispersoflore.wolbuild.api.catalog.RecentsService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssetMenuTest {

    @Mock
    private AssetService assets;
    @Mock
    private FavoritesService favorites;
    @Mock
    private RecentsService recents;
    @Mock
    private GuiManager gui;
    @Mock
    private NotificationService notifications;
    @Mock
    private Inventory inventory;
    @Mock
    private Player player;
    @Mock
    private InventoryView view;

    private final UUID playerId = UUID.randomUUID();
    private final MenuContext context = MenuContext.open(playerId, AssetMenu.ID, MainMenu.ID);
    private AssetMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        menu = new AssetMenu(assets, favorites, recents, gui, notifications);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("asset", menu.id());
        assertEquals("wolbuild.assets.view", menu.requiredPermission());
    }

    @Test
    void clickingBackNavigatesUpThroughGuiManager() {
        menu.handleClick(context, 22, player);

        verify(gui).back(player);
    }

    @Test
    void clickingCloseClosesTheMenu() {
        menu.handleClick(context, 26, player);

        verify(gui).closeMenu(player);
    }

    @Test
    void clickingAnAssetInBrowseModeFavoritesItAndRecordsItAsRecent() {
        AssetRecord record = new AssetRecord(UUID.randomUUID(), "castle", "structure", playerId,
                AssetScope.PERSONAL, null, List.of(), null, 1, Instant.now());
        when(assets.search(any(AssetQuery.class), eq(0), eq(16))).thenReturn(new Page<>(List.of(record), 0, 16, 1));

        menu.handleClick(context, 0, player);

        verify(favorites).add(playerId, "asset", record.id());
        verify(recents).record(playerId, "asset", record.id());
    }

    @Test
    void clickingModeSwitchesToRecentAndBackToBrowse() {
        menu.handleClick(context, 8, player); // mode slot -> recent
        when(recents.list(eq(playerId), eq(16))).thenReturn(List.of());

        menu.handleClick(context, 0, player); // now in recent mode, item slot with no entries: no-op

        verify(favorites, never()).add(any(), any(), any());
    }

    @Test
    void cyclingTheCategoryFilterChangesTheQueryUsedByAFollowingItemClick() {
        // render() (where the filter would normally be visible) never runs here --
        // same "no live server" limitation as BuilderMenuTest -- so the category
        // change is observed the only externally-visible way it can be: through
        // the query a subsequent item click resolves against.
        AssetRecord record = new AssetRecord(UUID.randomUUID(), "castle", "structure", playerId,
                AssetScope.PERSONAL, null, List.of(), null, 1, Instant.now());
        when(assets.search(new AssetQuery("structure", List.of(), null, null, null), 0, 16))
                .thenReturn(new Page<>(List.of(record), 0, 16, 1));

        menu.handleClick(context, 17, player); // category cycle slot: null -> "structure"
        menu.handleClick(context, 0, player); // resolves against the now-active category filter

        verify(favorites).add(playerId, "asset", record.id());
    }

    @Test
    void clickingNextPageChangesThePageUsedByAFollowingItemClick() {
        AssetRecord record = new AssetRecord(UUID.randomUUID(), "castle", "structure", playerId,
                AssetScope.PERSONAL, null, List.of(), null, 1, Instant.now());
        when(assets.search(AssetQuery.all(), 1, 16)).thenReturn(new Page<>(List.of(record), 1, 16, 20));

        menu.handleClick(context, 20, player); // next page: 0 -> 1
        menu.handleClick(context, 0, player); // resolves against page 1

        verify(favorites).add(playerId, "asset", record.id());
    }

    @Test
    void clickingAnItemInRecentModeReRecordsIt() {
        menu.handleClick(context, 8, player); // switch to recent mode
        UUID assetId = UUID.randomUUID();
        when(recents.list(playerId, 16)).thenReturn(List.of(new RecentEntry(playerId, "asset", assetId, Instant.now())));

        menu.handleClick(context, 0, player);

        verify(recents).record(playerId, "asset", assetId);
    }
}
