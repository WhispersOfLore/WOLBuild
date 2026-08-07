package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.builder.BuilderSession;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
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

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link BuilderMenu#render} isn't covered directly here: it constructs
 * real {@code ItemStack}/{@code ItemMeta} instances via {@link MainMenu#button},
 * which need a live Paper server ({@code Bukkit.setServer(mock)} itself
 * throws -- {@code ServerBuildInfo} is only populated by a real server
 * start). {@code inventory.getHolder()} is deliberately left unstubbed
 * (defaults to null) so {@code refresh()}'s {@code instanceof WolMenuHolder}
 * guard skips the real re-render after each click, keeping these tests
 * focused on click dispatch -- the thing actually under test. Same category
 * of gap as this project's other "no live server" limitations; see
 * memory/known-issues.md.
 */
@ExtendWith(MockitoExtension.class)
class BuilderMenuTest {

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
    private final MenuContext context = MenuContext.open(playerId, BuilderMenu.ID, MainMenu.ID);
    private BuilderMenu menu;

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
        menu = new BuilderMenu(builder, gui, notifications);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("builder", menu.id());
        assertEquals("wolbuild.builder.mode", menu.requiredPermission());
    }

    @Test
    void clickingSessionStartsASessionWhenNoneIsActive() {
        when(builder.activeSession(playerId)).thenReturn(Optional.empty());
        when(builder.startSession(player)).thenReturn(BuilderResult.success("session-started"));

        menu.handleClick(context, 10, player);

        verify(builder).startSession(player);
        verify(notifications).notify(eq(player), any(Notification.class));
    }

    @Test
    void clickingSessionEndsTheSessionWhenOneIsActive() {
        when(builder.activeSession(playerId)).thenReturn(Optional.of(BuilderSession.start(playerId)));
        when(builder.endSession(playerId, BuilderSessionEndReason.PLAYER_REQUEST))
                .thenReturn(BuilderResult.success("session-ended"));

        menu.handleClick(context, 10, player);

        verify(builder).endSession(playerId, BuilderSessionEndReason.PLAYER_REQUEST);
    }

    @Test
    void clickingSelectSubmitsASelectOperation() {
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.select())))
                .thenReturn(BuilderResult.success("selection-tracked"));

        menu.handleClick(context, 12, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.select());
    }

    @Test
    void clickingCopySubmitsACopyOperation() {
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.copy())))
                .thenReturn(BuilderResult.success("copy-applied"));

        menu.handleClick(context, 13, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.copy());
    }

    @Test
    void clickingPasteSubmitsAPasteRequestAtThePlayersLocation() {
        BlockPosition expected = new BlockPosition("world", 10, 64, 20);
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.pasteRequest(expected))))
                .thenReturn(BuilderResult.success("paste-prepared"));

        menu.handleClick(context, 14, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.pasteRequest(expected));
    }

    @Test
    void clickingUndoSubmitsAnUndoOperation() {
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.undo())))
                .thenReturn(BuilderResult.success("undo-applied"));

        menu.handleClick(context, 15, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.undo());
    }

    @Test
    void clickingRedoSubmitsARedoOperation() {
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.redo())))
                .thenReturn(BuilderResult.success("redo-applied"));

        menu.handleClick(context, 16, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.redo());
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
    void aFailedOperationIsStillReportedToThePlayer() {
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.copy())))
                .thenReturn(BuilderResult.failure("no-selection", "Create a selection first."));

        menu.handleClick(context, 13, player);

        verify(notifications).notify(eq(player), any(Notification.class));
    }
}
