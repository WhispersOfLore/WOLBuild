package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.api.wego.MappingAuthorityMode;
import net.whispersoflore.wolbuild.api.wego.MappingResult;
import net.whispersoflore.wolbuild.api.wego.WeGoMapping;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeGoMenuTest {

    @Mock
    private WeGoMappingService mappings;
    @Mock
    private IntegrationService integrations;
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
    private final MenuContext context = MenuContext.open(playerId, WeGoMenu.ID, MainMenu.ID);
    private WeGoMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        lenient().when(integrations.status(org.mockito.ArgumentMatchers.anyString())).thenReturn(Optional.empty());
        menu = new WeGoMenu(mappings, integrations, gui, notifications);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("wego", menu.id());
        assertEquals("wolbuild.admin", menu.requiredPermission());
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
    void clickingAMappingRemovesIt() {
        WeGoMapping mapping = new WeGoMapping(UUID.randomUUID(), "role", "ext-1", "project", UUID.randomUUID(),
                MappingAuthorityMode.LOCAL, Instant.now());
        when(mappings.list(player)).thenReturn(List.of(mapping));
        when(mappings.remove(player, mapping.id())).thenReturn(MappingResult.removed());

        menu.handleClick(context, 9, player);

        verify(mappings).remove(player, mapping.id());
    }

    @Test
    void clickingAnEmptySlotDoesNothing() {
        when(mappings.list(player)).thenReturn(List.of());

        menu.handleClick(context, 9, player);

        verify(mappings, never()).remove(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
