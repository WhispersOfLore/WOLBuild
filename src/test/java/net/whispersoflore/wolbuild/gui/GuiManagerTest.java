package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.kyori.adventure.text.Component;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuiManagerTest {

    private static final class FakeMenu implements WolMenu {
        private final String id;
        private final String permission;
        final List<Integer> clickedSlots = new ArrayList<>();
        int renderCount = 0;

        FakeMenu(String id, String permission) {
            this.id = id;
            this.permission = permission;
        }

        @Override
        public String id() {
            return id;
        }

        @Override
        public String title() {
            return id;
        }

        @Override
        public int size() {
            return 9;
        }

        @Override
        public String requiredPermission() {
            return permission;
        }

        @Override
        public void render(MenuContext context, Inventory inventory, Player player) {
            renderCount++;
        }

        @Override
        public void handleClick(MenuContext context, int slot, Player player) {
            clickedSlots.add(slot);
        }
    }

    @Mock
    private AuthorizationService authorization;
    @Mock
    private NotificationService notifications;
    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;
    @Mock
    private Player player;
    @Mock
    private Inventory inventory;
    @Mock
    private InventoryView view;

    private final UUID playerId = UUID.randomUUID();
    private MenuRegistry registry;
    private MenuContextManager contexts;
    private GuiManager gui;
    private FakeMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        lenient().when(server.createInventory(any(InventoryHolder.class), anyInt(), any(Component.class))).thenReturn(inventory);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);

        registry = new MenuRegistry();
        contexts = new MenuContextManager();
        gui = new GuiManager(registry, contexts, authorization, notifications, server,
                new WolLogger(Logger.getLogger("test"), () -> false));

        menu = new FakeMenu("menu-a", "wolbuild.use");
        registry.register(menu);
    }

    private void allow(String permission) {
        when(authorization.authorize(eq(new AuthorizationRequest(playerId, permission))))
                .thenReturn(AuthorizationDecision.allow("granted"));
    }

    private void deny(String permission) {
        when(authorization.authorize(eq(new AuthorizationRequest(playerId, permission))))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
    }

    // --- menu lifecycle ---

    @Test
    void openMenuTracksContextAndRendersAndOpensTheInventory() {
        allow("wolbuild.use");

        gui.openMenu(player, "menu-a");

        assertTrue(gui.activeContext(playerId).isPresent());
        assertEquals("menu-a", gui.activeContext(playerId).orElseThrow().menuId());
        assertEquals(1, menu.renderCount);
        verify(player).openInventory(inventory);
    }

    @Test
    void handleCloseRemovesTheTrackedContext() {
        allow("wolbuild.use");
        gui.openMenu(player, "menu-a");

        gui.handleClose(player);

        assertTrue(gui.activeContext(playerId).isEmpty());
    }

    @Test
    void backNavigatesToTheReturnRoute() {
        allow("wolbuild.use");
        FakeMenu previous = new FakeMenu("menu-b", "wolbuild.use");
        registry.register(previous);
        gui.openMenu(player, "menu-b");
        gui.openMenu(player, "menu-a", "menu-b");

        gui.back(player);

        assertEquals("menu-b", gui.activeContext(playerId).orElseThrow().menuId());
    }

    @Test
    void backClosesWhenThereIsNoReturnRoute() {
        allow("wolbuild.use");
        gui.openMenu(player, "menu-a");

        gui.back(player);

        verify(player).closeInventory();
    }

    // --- permission checks ---

    @Test
    void openMenuIsDeniedWithoutPermission() {
        deny("wolbuild.use");

        gui.openMenu(player, "menu-a");

        assertTrue(gui.activeContext(playerId).isEmpty());
        verify(player, never()).openInventory(any(Inventory.class));
        verify(notifications).notify(eq(player), any(Notification.class));
    }

    @Test
    void handleClickClosesTheMenuWhenPermissionIsRevokedMidSession() {
        allow("wolbuild.use");
        gui.openMenu(player, "menu-a");
        deny("wolbuild.use");

        gui.handleClick(player, 0);

        assertTrue(menu.clickedSlots.isEmpty(), "the menu's own click handler must not run once permission is denied");
        verify(player).closeInventory();
        verify(notifications, times(1)).notify(eq(player), any(Notification.class));
    }

    // --- invalid actions ---

    @Test
    void openMenuIsANoOpForAnUnknownMenuId() {
        gui.openMenu(player, "does-not-exist");

        assertTrue(gui.activeContext(playerId).isEmpty());
        verify(player, never()).openInventory(any(Inventory.class));
    }

    @Test
    void handleClickIsANoOpWithoutAnActiveContext() {
        gui.handleClick(player, 0);

        assertTrue(menu.clickedSlots.isEmpty());
    }

    @Test
    void handleClickIsANoOpForAnOutOfRangeSlot() {
        allow("wolbuild.use");
        gui.openMenu(player, "menu-a");

        gui.handleClick(player, 999);

        assertTrue(menu.clickedSlots.isEmpty());
    }

    // --- state transitions ---

    @Test
    void handleClickDispatchesToTheMenuWhenValid() {
        allow("wolbuild.use");
        gui.openMenu(player, "menu-a");

        gui.handleClick(player, 3);

        assertEquals(List.of(3), menu.clickedSlots);
    }

    @Test
    void openingASecondMenuReplacesTheTrackedContext() {
        allow("wolbuild.use");
        FakeMenu second = new FakeMenu("menu-c", "wolbuild.use");
        registry.register(second);

        gui.openMenu(player, "menu-a");
        gui.openMenu(player, "menu-c");

        assertEquals("menu-c", gui.activeContext(playerId).orElseThrow().menuId());
        assertFalse(gui.activeContext(playerId).orElseThrow().menuId().equals("menu-a"));
    }
}
