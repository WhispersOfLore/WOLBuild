package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaskMenuTest {

    @Mock
    private GuiManager gui;
    @Mock
    private Player player;

    private final UUID playerId = UUID.randomUUID();
    private final MenuContext context = MenuContext.open(playerId, MaskMenu.ID, SelectionMenu.ID);
    private ToolActionTracker toolActions;
    private MaskMenu menu;

    @BeforeEach
    void setUp() {
        toolActions = new ToolActionTracker();
        menu = new MaskMenu(gui, toolActions);
        lenient().when(player.getUniqueId()).thenReturn(playerId);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("mask", menu.id());
        assertEquals("wolbuild.tools.replace", menu.requiredPermission());
    }

    @Test
    void clickingAirQueuesAReplaceActionWithTheAirMaskAndOpensThePatternLibrary() {
        menu.handleClick(context, 11, player);

        ToolActionTracker.PendingAction pending = toolActions.get(playerId).orElseThrow();
        assertEquals(BuilderOperationType.REPLACE_BLOCKS, pending.type());
        assertEquals("air", pending.mask());
        verify(gui).openMenu(player, PatternLibraryMenu.ID, SelectionMenu.ID);
    }

    @Test
    void clickingSolidQueuesTheSolidMask() {
        menu.handleClick(context, 13, player);

        assertEquals("#solid", toolActions.get(playerId).orElseThrow().mask());
    }

    @Test
    void clickingLiquidQueuesTheLiquidMask() {
        menu.handleClick(context, 15, player);

        assertEquals("#liquid", toolActions.get(playerId).orElseThrow().mask());
    }

    @Test
    void clickingBackNavigatesBackWithoutQueuingAnAction() {
        menu.handleClick(context, 22, player);

        verify(gui).back(player);
        assertTrue(toolActions.get(playerId).isEmpty());
    }

    @Test
    void clickingCloseClosesTheMenu() {
        menu.handleClick(context, 26, player);

        verify(gui).closeMenu(player);
    }
}
