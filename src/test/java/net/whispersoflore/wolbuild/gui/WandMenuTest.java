package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.wand.WandSettings;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Click dispatch only -- {@code render()} isn't covered here; see {@code BuilderMenuTest}'s class javadoc for why. */
@ExtendWith(MockitoExtension.class)
class WandMenuTest {

    @Mock
    private WandService wand;
    @Mock
    private AuthorizationService authorization;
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
    private final MenuContext context = MenuContext.open(playerId, WandMenu.ID, WorldEditToolsMenu.ID);
    private WandMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        menu = new WandMenu(wand, authorization, gui, notifications);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("wand", menu.id());
        assertEquals("wolbuild.wand.use", menu.requiredPermission());
    }

    @Test
    void clickingGiveWandGivesTheWand() {
        menu.handleClick(context, 10, player);

        verify(wand).giveWand(player);
    }

    @Test
    void togglingShowSelectionRequiresWandManagePermission() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.wand.manage")))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));

        menu.handleClick(context, 13, player);

        verify(wand, never()).updateSettings(any());
    }

    @Test
    void togglingShowSelectionFlipsTheCurrentValue() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.wand.manage")))
                .thenReturn(AuthorizationDecision.allow("granted"));
        when(wand.settings()).thenReturn(new WandSettings("WOODEN_AXE", true, true));

        menu.handleClick(context, 13, player);

        ArgumentCaptor<WandSettings> captor = ArgumentCaptor.forClass(WandSettings.class);
        verify(wand).updateSettings(captor.capture());
        assertEquals(false, captor.getValue().showSelection());
        assertEquals(true, captor.getValue().showCoordinates());
    }

    @Test
    void togglingShowCoordinatesFlipsOnlyThatField() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.wand.manage")))
                .thenReturn(AuthorizationDecision.allow("granted"));
        when(wand.settings()).thenReturn(new WandSettings("WOODEN_AXE", true, true));

        menu.handleClick(context, 14, player);

        ArgumentCaptor<WandSettings> captor = ArgumentCaptor.forClass(WandSettings.class);
        verify(wand).updateSettings(captor.capture());
        assertEquals(true, captor.getValue().showSelection());
        assertEquals(false, captor.getValue().showCoordinates());
    }

    @Test
    void clickingMaterialCyclesToTheNextCuratedMaterial() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.wand.manage")))
                .thenReturn(AuthorizationDecision.allow("granted"));
        when(wand.settings()).thenReturn(new WandSettings("WOODEN_AXE", true, true));

        menu.handleClick(context, 12, player);

        ArgumentCaptor<WandSettings> captor = ArgumentCaptor.forClass(WandSettings.class);
        verify(wand).updateSettings(captor.capture());
        assertEquals("STICK", captor.getValue().material());
    }

    @Test
    void materialCycleWrapsAroundToTheFirstEntry() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.wand.manage")))
                .thenReturn(AuthorizationDecision.allow("granted"));
        when(wand.settings()).thenReturn(new WandSettings("GOLDEN_HOE", true, true));

        menu.handleClick(context, 12, player);

        ArgumentCaptor<WandSettings> captor = ArgumentCaptor.forClass(WandSettings.class);
        verify(wand).updateSettings(captor.capture());
        assertEquals("WOODEN_AXE", captor.getValue().material());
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
