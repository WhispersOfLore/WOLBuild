package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import net.whispersoflore.wolbuild.api.pattern.PatternService;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatternLibraryMenuTest {

    @Mock
    private PatternService patterns;
    @Mock
    private BuilderService builder;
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
    private final MenuContext context = MenuContext.open(playerId, PatternLibraryMenu.ID, WorldEditToolsMenu.ID);
    private final PatternRecord record = new PatternRecord(UUID.randomUUID(), "Castle Wall", "Castle",
            List.of(new PatternBlock("stone_bricks", 100)), null, Instant.now());
    private ToolActionTracker toolActions;
    private PatternLibraryMenu menu;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(player.getOpenInventory()).thenReturn(view);
        lenient().when(view.getTopInventory()).thenReturn(inventory);
        lenient().when(patterns.list()).thenReturn(List.of(record));
        toolActions = new ToolActionTracker();
        menu = new PatternLibraryMenu(patterns, builder, authorization, gui, notifications, toolActions);
    }

    @Test
    void idAndPermissionMatchTheDocumentedContract() {
        assertEquals("patterns", menu.id());
        assertEquals("wolbuild.patterns.view", menu.requiredPermission());
    }

    @Test
    void clickingAPatternInBrowseModeJustSelectsItWithoutSubmittingAnOperation() {
        menu.handleClick(context, 0, player);

        verify(builder, never()).submitOperation(any(), any());
    }

    @Test
    void clickingAPatternWithAPendingSetActionAppliesItAndReturnsToSelection() {
        toolActions.set(playerId, new ToolActionTracker.PendingAction(BuilderOperationType.SET_BLOCKS, null));
        when(patterns.asWorldEditInput(record.id())).thenReturn(Optional.of("stone_bricks"));
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.setBlocks("stone_bricks"))))
                .thenReturn(BuilderResult.success("set-applied"));

        menu.handleClick(context, 0, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.setBlocks("stone_bricks"));
        assertTrue(toolActions.get(playerId).isEmpty());
        verify(gui).openMenu(player, SelectionMenu.ID);
    }

    @Test
    void clickingAPatternWithAPendingReplaceActionAppliesTheMaskAndPattern() {
        toolActions.set(playerId, new ToolActionTracker.PendingAction(BuilderOperationType.REPLACE_BLOCKS, "#solid"));
        when(patterns.asWorldEditInput(record.id())).thenReturn(Optional.of("stone_bricks"));
        when(builder.submitOperation(eq(player), eq(BuilderOperationRequest.replaceBlocks("#solid", "stone_bricks"))))
                .thenReturn(BuilderResult.success("replace-applied"));

        menu.handleClick(context, 0, player);

        verify(builder).submitOperation(player, BuilderOperationRequest.replaceBlocks("#solid", "stone_bricks"));
    }

    @Test
    void applyingAPatternWithNoBlocksFailsWithoutSubmittingAnOperation() {
        toolActions.set(playerId, new ToolActionTracker.PendingAction(BuilderOperationType.SET_BLOCKS, null));
        when(patterns.asWorldEditInput(record.id())).thenReturn(Optional.empty());

        menu.handleClick(context, 0, player);

        verify(builder, never()).submitOperation(any(), any());
    }

    @Test
    void duplicateRequiresPatternsManagePermission() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.patterns.manage")))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
        menu.handleClick(context, 0, player); // select first

        menu.handleClick(context, 38, player);

        verify(patterns, never()).duplicate(any(), any());
    }

    @Test
    void duplicateCallsPatternServiceWhenAuthorizedAndAPatternIsSelected() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.patterns.manage")))
                .thenReturn(AuthorizationDecision.allow("granted"));
        when(patterns.get(record.id())).thenReturn(Optional.of(record));
        when(patterns.duplicate(eq(record.id()), any())).thenReturn(Optional.of(record));
        menu.handleClick(context, 0, player); // select first

        menu.handleClick(context, 38, player);

        verify(patterns).duplicate(eq(record.id()), any());
    }

    @Test
    void deleteRequiresPatternsManagePermission() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.patterns.manage")))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
        menu.handleClick(context, 0, player);

        menu.handleClick(context, 40, player);

        verify(patterns, never()).delete(any());
    }

    @Test
    void deleteCallsPatternServiceWhenAuthorizedAndAPatternIsSelected() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.patterns.manage")))
                .thenReturn(AuthorizationDecision.allow("granted"));
        when(patterns.delete(record.id())).thenReturn(true);
        menu.handleClick(context, 0, player);

        menu.handleClick(context, 40, player);

        verify(patterns).delete(record.id());
    }

    @Test
    void deleteDoesNothingWhenNoPatternIsSelected() {
        when(authorization.authorize(new AuthorizationRequest(playerId, "wolbuild.patterns.manage")))
                .thenReturn(AuthorizationDecision.allow("granted"));

        menu.handleClick(context, 40, player);

        verify(patterns, never()).delete(any());
    }

    @Test
    void clickingCloseClosesTheMenu() {
        menu.handleClick(context, 44, player);

        verify(gui).closeMenu(player);
    }
}
