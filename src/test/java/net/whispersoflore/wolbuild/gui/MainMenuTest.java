package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * {@link MainMenu#render} isn't covered here: it constructs real {@code
 * ItemStack}/{@code ItemMeta} instances, which need {@code Bukkit.getServer()}
 * populated by a genuine Paper bootstrap ({@code Bukkit.setServer(mock)}
 * itself throws -- {@code ServerBuildInfo} is only populated by a real
 * server start). Same category of gap as this project's other "no live
 * server" limitations; see memory/known-issues.md. Click dispatch, which
 * doesn't touch item construction, is fully covered.
 */
@ExtendWith(MockitoExtension.class)
class MainMenuTest {

    @Mock
    private Player player;
    @Mock
    private GuiManager gui;
    @Mock
    private MenuRegistry registry;
    @Mock
    private IntegrationService integrations;

    private final MenuContext context = MenuContext.open(UUID.randomUUID(), MainMenu.ID, null);
    private MainMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(registry.get(org.mockito.ArgumentMatchers.anyString())).thenReturn(Optional.empty());
        lenient().when(integrations.status(org.mockito.ArgumentMatchers.anyString())).thenReturn(Optional.empty());
        menu = new MainMenu(gui, registry, integrations);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("main", menu.id());
        assertEquals("wolbuild.use", menu.requiredPermission());
    }

    @Test
    void clickingBuilderOpensTheBuilderMenuWithMainAsTheReturnRoute() {
        menu.handleClick(context, 10, player);

        verify(gui).openMenu(player, BuilderMenu.ID, MainMenu.ID);
    }

    @Test
    void clickingCloseClosesTheMenu() {
        menu.handleClick(context, 22, player);

        verify(gui).closeMenu(player);
    }

    @Test
    void clickingAnUnassignedSlotDoesNothing() {
        menu.handleClick(context, 0, player);

        verifyNoInteractions(gui);
    }
}
