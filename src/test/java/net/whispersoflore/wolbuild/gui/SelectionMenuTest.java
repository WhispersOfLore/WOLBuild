package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Click dispatch only -- {@code render()} isn't covered here; see {@code BuilderMenuTest}'s class javadoc for why. */
@ExtendWith(MockitoExtension.class)
class SelectionMenuTest {

    @Mock
    private BuilderService builder;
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
    @Mock
    private World world;
    @Mock
    private Location location;

    private final UUID playerId = UUID.randomUUID();
    private final MenuContext context = MenuContext.open(playerId, SelectionMenu.ID, WorldEditToolsMenu.ID);
    private ToolActionTracker toolActions;
    private SelectionMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        lenient().when(player.getLocation()).thenReturn(location);
        lenient().when(location.getWorld()).thenReturn(world);
        lenient().when(location.getBlockX()).thenReturn(10);
        lenient().when(location.getBlockY()).thenReturn(64);
        lenient().when(location.getBlockZ()).thenReturn(20);
        lenient().when(world.getName()).thenReturn("world");
        toolActions = new ToolActionTracker();
        menu = new SelectionMenu(builder, gui, notifications, toolActions);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("selection", menu.id());
        assertEquals("wolbuild.tools.use", menu.requiredPermission());
    }

    @Test
    void clickingPosition1SubmitsSetPosition1AtThePlayersLocation() {
        BlockPosition expected = new BlockPosition("world", 10, 64, 20);
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.setPosition1(expected))))
                .thenReturn(BuilderResult.success("set-position-1-applied"));

        menu.handleClick(context, 10, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.setPosition1(expected));
    }

    @Test
    void clickingPosition2SubmitsSetPosition2AtThePlayersLocation() {
        BlockPosition expected = new BlockPosition("world", 10, 64, 20);
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.setPosition2(expected))))
                .thenReturn(BuilderResult.success("set-position-2-applied"));

        menu.handleClick(context, 11, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.setPosition2(expected));
    }

    @Test
    void clickingClearSubmitsClearSelection() {
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.clearSelection())))
                .thenReturn(BuilderResult.success("clear-selection-applied"));

        menu.handleClick(context, 12, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.clearSelection());
    }

    @Test
    void clickingSetQueuesAPendingSetActionAndOpensThePatternLibrary() {
        menu.handleClick(context, 15, player);

        assertEquals(BuilderOperationType.SET_BLOCKS, toolActions.get(playerId).orElseThrow().type());
        verify(gui).openMenu(player, PatternLibraryMenu.ID, SelectionMenu.ID);
    }

    @Test
    void clickingReplaceOpensTheMaskMenuWithoutQueuingAnActionYet() {
        menu.handleClick(context, 16, player);

        assertEquals(true, toolActions.get(playerId).isEmpty());
        verify(gui).openMenu(player, MaskMenu.ID, SelectionMenu.ID);
    }

    @Test
    void clickingBackNavigatesBack() {
        menu.handleClick(context, 22, player);

        verify(gui).back(player);
    }

    @Test
    void clickingCloseClosesTheMenu() {
        menu.handleClick(context, 26, player);

        verify(gui).closeMenu(player);
    }

    @Test
    void failedOperationsStillNotifyThePlayer() {
        BlockPosition expected = new BlockPosition("world", 10, 64, 20);
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.setPosition1(expected))))
                .thenReturn(BuilderResult.failure("no-active-session", "Start a builder session first."));

        menu.handleClick(context, 10, player);

        verify(notifications).notify(eq(player), any(Notification.class));
    }
}
