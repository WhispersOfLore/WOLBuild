package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SettingsMenuTest {

    @Mock
    private AuthorizationService authorization;
    @Mock
    private IntegrationService integrations;
    @Mock
    private GuiManager gui;
    @Mock
    private Player player;

    private final MenuContext context = MenuContext.open(UUID.randomUUID(), SettingsMenu.ID, MainMenu.ID);
    private SettingsMenu menu;

    @BeforeEach
    void setUp() {
        menu = new SettingsMenu(authorization, integrations, gui);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("settings", menu.id());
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
    void clickingACapabilityRowDoesNothingSincePanelIsReadOnly() {
        menu.handleClick(context, 10, player);

        verifyNoInteractions(gui, authorization, integrations);
    }
}
