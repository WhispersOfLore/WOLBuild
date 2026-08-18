package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.MenuContext;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WorldEditToolsMenuTest {

    @Mock
    private GuiManager gui;
    @Mock
    private MenuRegistry registry;
    @Mock
    private Player player;

    private final MenuContext context = MenuContext.open(UUID.randomUUID(), WorldEditToolsMenu.ID, MainMenu.ID);
    private WorldEditToolsMenu menu;

    @BeforeEach
    void setUp() {
        menu = new WorldEditToolsMenu(gui, registry);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("worldedit-tools", menu.id());
        assertEquals("wolbuild.tools.use", menu.requiredPermission());
    }

    @Test
    void clickingSelectionOpensTheSelectionMenu() {
        menu.handleClick(context, 10, player);

        verify(gui).openMenu(player, SelectionMenu.ID, WorldEditToolsMenu.ID);
    }

    @Test
    void clickingPatternsOpensThePatternLibrary() {
        menu.handleClick(context, 12, player);

        verify(gui).openMenu(player, PatternLibraryMenu.ID, WorldEditToolsMenu.ID);
    }

    @Test
    void clickingWandOpensTheWandMenu() {
        menu.handleClick(context, 14, player);

        verify(gui).openMenu(player, WandMenu.ID, WorldEditToolsMenu.ID);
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
}
