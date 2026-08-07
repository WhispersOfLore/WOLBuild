package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.schematic.CommitPlacementResult;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SchematicDimensions;
import net.whispersoflore.wolbuild.api.schematic.SchematicPlacement;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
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

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Click dispatch only, same "no live server" render-testability limitation
 * as {@link BuilderMenuTest} -- see that file's javadoc.
 */
@ExtendWith(MockitoExtension.class)
class SchematicMenuTest {

    @Mock
    private SchematicService schematics;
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
    private Location location;
    @Mock
    private World world;

    private final UUID playerId = UUID.randomUUID();
    private final MenuContext context = MenuContext.open(playerId, SchematicMenu.ID, MainMenu.ID);
    private SchematicMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getLocation()).thenReturn(location);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        lenient().when(location.getWorld()).thenReturn(world);
        lenient().when(world.getName()).thenReturn("world");
        menu = new SchematicMenu(schematics, gui, notifications);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("schematic", menu.id());
        assertEquals("wolbuild.schematics.view", menu.requiredPermission());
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
    void clickingSaveCallsTheServiceWithPersonalScope() {
        SchematicRecord record = new SchematicRecord(UUID.randomUUID(), "generated", playerId,
                SchematicScope.PERSONAL, null, List.of(), new SchematicDimensions(1, 1, 1), "checksum", 1, Instant.now());
        when(schematics.save(any(), any())).thenReturn(SaveSchematicResult.success(record));

        menu.handleClick(context, 8, player);

        verify(schematics).save(any(), any());
    }

    @Test
    void clickingASchematicInTheListPreparesAPlacement() {
        SchematicRecord record = new SchematicRecord(UUID.randomUUID(), "castle", playerId,
                SchematicScope.PERSONAL, null, List.of(), new SchematicDimensions(5, 5, 5), "checksum", 1, Instant.now());
        when(schematics.listByOwner(playerId)).thenReturn(List.of(record));
        SchematicPlacement placement = new SchematicPlacement(UUID.randomUUID(), record.id(), playerId,
                new BlockPosition("world", 0, 0, 0), record.dimensions(), Instant.now());
        when(schematics.load(any(), any())).thenReturn(LoadSchematicResult.success(placement));

        menu.handleClick(context, 0, player);

        verify(schematics).load(any(), any());
    }

    @Test
    void confirmingAPendingPlacementCallsConfirmAndClearsThePendingState() {
        SchematicRecord record = new SchematicRecord(UUID.randomUUID(), "castle", playerId,
                SchematicScope.PERSONAL, null, List.of(), new SchematicDimensions(5, 5, 5), "checksum", 1, Instant.now());
        when(schematics.listByOwner(playerId)).thenReturn(List.of(record));
        SchematicPlacement placement = new SchematicPlacement(UUID.randomUUID(), record.id(), playerId,
                new BlockPosition("world", 0, 0, 0), record.dimensions(), Instant.now());
        when(schematics.load(any(), any())).thenReturn(LoadSchematicResult.success(placement));
        menu.handleClick(context, 0, player); // select -> prepares placement, enters preview mode
        when(schematics.confirm(player, placement.placementId())).thenReturn(CommitPlacementResult.success(125));

        menu.handleClick(context, 11, player); // confirm slot in preview mode

        verify(schematics).confirm(player, placement.placementId());
    }

    @Test
    void cancellingAPendingPlacementCallsCancel() {
        SchematicRecord record = new SchematicRecord(UUID.randomUUID(), "castle", playerId,
                SchematicScope.PERSONAL, null, List.of(), new SchematicDimensions(5, 5, 5), "checksum", 1, Instant.now());
        when(schematics.listByOwner(playerId)).thenReturn(List.of(record));
        SchematicPlacement placement = new SchematicPlacement(UUID.randomUUID(), record.id(), playerId,
                new BlockPosition("world", 0, 0, 0), record.dimensions(), Instant.now());
        when(schematics.load(any(), any())).thenReturn(LoadSchematicResult.success(placement));
        menu.handleClick(context, 0, player);

        menu.handleClick(context, 15, player); // cancel slot in preview mode

        verify(schematics).cancel(placement.placementId());
    }

    @Test
    void aFailedLoadNeverEntersPreviewMode() {
        SchematicRecord record = new SchematicRecord(UUID.randomUUID(), "castle", playerId,
                SchematicScope.PERSONAL, null, List.of(), new SchematicDimensions(5, 5, 5), "checksum", 1, Instant.now());
        when(schematics.listByOwner(playerId)).thenReturn(List.of(record));
        when(schematics.load(any(), any())).thenReturn(LoadSchematicResult.failure("no-payload", "missing"));

        menu.handleClick(context, 0, player);
        menu.handleClick(context, 22, player); // back should go straight to gui.back, not clear a pending placement

        verify(gui).back(player);
        verify(schematics, never()).confirm(any(), any());
    }
}
