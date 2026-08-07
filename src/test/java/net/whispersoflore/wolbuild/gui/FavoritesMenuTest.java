package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoritesMenuTest {

    @Mock
    private FavoritesService favorites;
    @Mock
    private SchematicService schematics;
    @Mock
    private AssetService assets;
    @Mock
    private GuiManager gui;
    @Mock
    private NotificationService notifications;
    @Mock
    private Player player;
    @Mock
    private Inventory inventory;
    @Mock
    private InventoryView view;

    private final UUID playerId = UUID.randomUUID();
    private final MenuContext context = MenuContext.open(playerId, FavoritesMenu.ID, MainMenu.ID);
    private FavoritesMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        menu = new FavoritesMenu(favorites, schematics, assets, gui, notifications);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("favorites", menu.id());
        assertEquals("wolbuild.use", menu.requiredPermission());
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
    void clickingAFavoriteRemovesIt() {
        FavoriteRecord record = new FavoriteRecord(playerId, "asset", UUID.randomUUID(), Instant.now());
        when(favorites.list(playerId)).thenReturn(List.of(record));

        menu.handleClick(context, 0, player);

        verify(favorites).remove(playerId, "asset", record.resourceId());
    }
}
