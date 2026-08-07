package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.api.project.ProjectStatus;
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
class ProjectMenuTest {

    @Mock
    private ProjectService projects;
    @Mock
    private GuiManager gui;
    @Mock
    private Player player;
    @Mock
    private Inventory inventory;
    @Mock
    private InventoryView view;

    private final UUID playerId = UUID.randomUUID();
    private final MenuContext context = MenuContext.open(playerId, ProjectMenu.ID, MainMenu.ID);
    private ProjectMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        menu = new ProjectMenu(projects, gui);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("project", menu.id());
        assertEquals("wolbuild.projects.view", menu.requiredPermission());
    }

    @Test
    void clickingCloseClosesTheMenu() {
        menu.handleClick(context, 26, player);

        verify(gui).closeMenu(player);
    }

    @Test
    void clickingBackWithNoSelectionNavigatesUpThroughGuiManager() {
        menu.handleClick(context, 22, player);

        verify(gui).back(player);
    }

    @Test
    void selectingAProjectThenBackReturnsToTheListWithoutLeavingTheMenu() {
        // render() (get/roleOf/listMembers) never runs here since inventory.getHolder()
        // is unstubbed (defaults to null) -- refresh()'s WolMenuHolder guard skips it,
        // same limitation BuilderMenuTest documents. Only the click-dispatch path,
        // which re-reads listForMember() directly, is under test.
        ProjectRecord record = new ProjectRecord(UUID.randomUUID(), "spire district", playerId, ProjectStatus.ACTIVE, Instant.now());
        when(projects.listForMember(playerId)).thenReturn(List.of(record));

        menu.handleClick(context, 0, player); // select the first project in the list
        menu.handleClick(context, 22, player); // back from detail view

        verify(gui, org.mockito.Mockito.never()).back(player);
    }

    @Test
    void selectingAnUnknownProjectDoesNothing() {
        when(projects.listForMember(playerId)).thenReturn(List.of());

        menu.handleClick(context, 0, player);

        verify(projects, org.mockito.Mockito.never()).get(org.mockito.ArgumentMatchers.any());
    }
}
