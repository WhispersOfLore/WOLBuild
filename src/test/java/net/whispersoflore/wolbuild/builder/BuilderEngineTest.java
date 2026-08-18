package net.whispersoflore.wolbuild.builder;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderSession;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
import net.whispersoflore.wolbuild.api.events.BuilderOperationEvent;
import net.whispersoflore.wolbuild.api.events.BuilderSessionStartEvent;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.OperationResult;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuilderEngineTest {

    @Mock
    private AuthorizationService authorization;
    @Mock
    private WorldEditService worldEdit;
    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;
    @Mock
    private Player actor;

    private final UUID actorId = UUID.randomUUID();
    private BuilderSessionManager sessions;
    private BuilderEngine engine;

    @BeforeEach
    void setUp() {
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        lenient().when(actor.getUniqueId()).thenReturn(actorId);
        sessions = new BuilderSessionManager();
        engine = new BuilderEngine(sessions, authorization, worldEdit, server, new WolLogger(Logger.getLogger("test"), () -> false));
    }

    private void allow(String permission) {
        when(authorization.authorize(eq(new AuthorizationRequest(actorId, permission))))
                .thenReturn(AuthorizationDecision.allow("granted"));
    }

    private void deny(String permission) {
        when(authorization.authorize(eq(new AuthorizationRequest(actorId, permission))))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
    }

    private void startActiveSession() {
        allow("wolbuild.builder.mode");
        engine.startSession(actor);
    }

    // --- session lifecycle ---

    @Test
    void startSessionCreatesAnActiveSessionWhenAuthorized() {
        allow("wolbuild.builder.mode");

        BuilderResult result = engine.startSession(actor);

        assertTrue(result.success());
        assertTrue(engine.activeSession(actorId).isPresent());
    }

    @Test
    void startSessionFailsWhenOneIsAlreadyActive() {
        startActiveSession();

        BuilderResult result = engine.startSession(actor);

        assertFalse(result.success());
        assertEquals("session-already-active", result.reasonCode());
    }

    @Test
    void endSessionRemovesTheActiveSession() {
        startActiveSession();

        BuilderResult result = engine.endSession(actorId, BuilderSessionEndReason.PLAYER_REQUEST);

        assertTrue(result.success());
        assertTrue(engine.activeSession(actorId).isEmpty());
    }

    @Test
    void endSessionFailsWhenNoneIsActive() {
        BuilderResult result = engine.endSession(actorId, BuilderSessionEndReason.PLAYER_REQUEST);

        assertFalse(result.success());
        assertEquals("no-active-session", result.reasonCode());
    }

    // --- permission denial ---

    @Test
    void startSessionFailsWhenPermissionIsDenied() {
        deny("wolbuild.builder.mode");

        BuilderResult result = engine.startSession(actor);

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
        assertTrue(engine.activeSession(actorId).isEmpty());
    }

    @Test
    void submitOperationFailsWhenPermissionIsDenied() {
        startActiveSession();
        deny("wolbuild.clipboard.copy");

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.copy());

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
    }

    @Test
    void submitOperationFailsWhenNoSessionIsActive() {
        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.copy());

        assertFalse(result.success());
        assertEquals("no-active-session", result.reasonCode());
    }

    // --- cancellable events ---

    @Test
    void startSessionFailsWhenTheStartEventIsCancelled() {
        allow("wolbuild.builder.mode");
        cancelEventsOfType(BuilderSessionStartEvent.class);

        BuilderResult result = engine.startSession(actor);

        assertFalse(result.success());
        assertEquals("start-cancelled", result.reasonCode());
        assertTrue(engine.activeSession(actorId).isEmpty());
    }

    @Test
    void submitOperationFailsWhenTheOperationEventIsCancelled() {
        startActiveSession();
        allow("wolbuild.tools.use");
        cancelEventsOfType(BuilderOperationEvent.class);

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.select());

        assertFalse(result.success());
        assertEquals("operation-cancelled", result.reasonCode());
    }

    private void cancelEventsOfType(Class<? extends Cancellable> type) {
        doAnswer(invocation -> {
            Object event = invocation.getArgument(0);
            if (type.isInstance(event)) {
                ((Cancellable) event).setCancelled(true);
            }
            return null;
        }).when(pluginManager).callEvent(any());
    }

    // --- successful operations ---

    @Test
    void selectTracksTheCurrentWorldEditSelectionOnTheSession() {
        startActiveSession();
        allow("wolbuild.tools.use");
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.select());

        assertTrue(result.success());
        assertEquals(bounds, engine.activeSession(actorId).orElseThrow().selection());
    }

    @Test
    void copyDelegatesToWorldEditServiceOnceASelectionIsTracked() {
        startActiveSession();
        allow("wolbuild.tools.use");
        allow("wolbuild.clipboard.copy");
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));
        engine.submitOperation(actor, BuilderOperationRequest.select());
        when(worldEdit.copySelectionToClipboard(actor)).thenReturn(OperationResult.success(1000));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.copy());

        assertTrue(result.success());
        assertEquals("copy-applied", result.reasonCode());
    }

    @Test
    void pasteRequestPreparesWithoutCallingWorldEditPaste() {
        startActiveSession();
        allow("wolbuild.clipboard.paste");
        RegionBounds clipboard = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 4, 4, 4));
        when(worldEdit.clipboardBounds(actor)).thenReturn(Optional.of(clipboard));
        BlockPosition target = new BlockPosition("world", 100, 64, 100);

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.pasteRequest(target));

        assertTrue(result.success());
        assertEquals("paste-prepared", result.reasonCode());
        assertEquals(target, engine.activeSession(actorId).orElseThrow().pendingPaste().target());
        org.mockito.Mockito.verify(worldEdit, org.mockito.Mockito.never()).paste(any(), any());
    }

    @Test
    void undoDelegatesToWorldEditService() {
        startActiveSession();
        allow("wolbuild.builder.mode");
        when(worldEdit.undo(actor)).thenReturn(OperationResult.success(12));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.undo());

        assertTrue(result.success());
        assertEquals("undo-applied", result.reasonCode());
    }

    @Test
    void redoDelegatesToWorldEditService() {
        startActiveSession();
        allow("wolbuild.builder.mode");
        when(worldEdit.redo(actor)).thenReturn(OperationResult.success(12));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.redo());

        assertTrue(result.success());
        assertEquals("redo-applied", result.reasonCode());
    }

    // --- failed operations ---

    @Test
    void selectFailsWhenNoWorldEditSelectionIsDefined() {
        startActiveSession();
        allow("wolbuild.tools.use");
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.empty());

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.select());

        assertFalse(result.success());
        assertEquals("no-selection", result.reasonCode());
    }

    @Test
    void copyFailsWhenNoSelectionHasBeenTrackedYet() {
        startActiveSession();
        allow("wolbuild.clipboard.copy");

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.copy());

        assertFalse(result.success());
        assertEquals("no-selection", result.reasonCode());
    }

    @Test
    void copyPropagatesAWorldEditFailure() {
        startActiveSession();
        allow("wolbuild.tools.use");
        allow("wolbuild.clipboard.copy");
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));
        engine.submitOperation(actor, BuilderOperationRequest.select());
        when(worldEdit.copySelectionToClipboard(actor)).thenReturn(OperationResult.failure("Copy failed: boom"));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.copy());

        assertFalse(result.success());
        assertEquals("copy-failed", result.reasonCode());
        assertEquals("Copy failed: boom", result.message());
    }

    @Test
    void pasteRequestFailsWhenTheClipboardIsEmpty() {
        startActiveSession();
        allow("wolbuild.clipboard.paste");
        when(worldEdit.clipboardBounds(actor)).thenReturn(Optional.empty());

        BuilderResult result = engine.submitOperation(actor,
                BuilderOperationRequest.pasteRequest(new BlockPosition("world", 0, 64, 0)));

        assertFalse(result.success());
        assertEquals("no-clipboard", result.reasonCode());
    }

    @Test
    void pasteRequestFailsWhenNoTargetIsSupplied() {
        startActiveSession();
        allow("wolbuild.clipboard.paste");

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.pasteRequest(null));

        assertFalse(result.success());
        assertEquals("missing-target", result.reasonCode());
    }

    @Test
    void undoPropagatesAWorldEditFailure() {
        startActiveSession();
        allow("wolbuild.builder.mode");
        when(worldEdit.undo(actor)).thenReturn(OperationResult.failure("Nothing to undo."));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.undo());

        assertFalse(result.success());
        assertEquals("undo-failed", result.reasonCode());
    }

    // --- WorldEdit Tools: pos1/pos2/clear/set/replace ---

    @Test
    void setPosition1DelegatesToWorldEditAndSyncsTheSessionSelection() {
        startActiveSession();
        allow("wolbuild.tools.use");
        BlockPosition target = new BlockPosition("world", 1, 64, 1);
        when(worldEdit.setPosition1(actor, target)).thenReturn(OperationResult.success(1));
        RegionBounds synced = new RegionBounds(target, new BlockPosition("world", 9, 64, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(synced));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.setPosition1(target));

        assertTrue(result.success());
        assertEquals(synced, engine.activeSession(actorId).orElseThrow().selection());
    }

    @Test
    void setPosition1FailsWhenNoTargetIsSupplied() {
        startActiveSession();
        allow("wolbuild.tools.use");

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.setPosition1(null));

        assertFalse(result.success());
        assertEquals("missing-target", result.reasonCode());
    }

    @Test
    void setPosition2DelegatesToWorldEdit() {
        startActiveSession();
        allow("wolbuild.tools.use");
        BlockPosition target = new BlockPosition("world", 5, 64, 5);
        when(worldEdit.setPosition2(actor, target)).thenReturn(OperationResult.success(1));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.empty());

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.setPosition2(target));

        assertTrue(result.success());
    }

    @Test
    void clearSelectionDelegatesToWorldEditAndDropsSessionSelection() {
        startActiveSession();
        allow("wolbuild.tools.use");
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));
        engine.submitOperation(actor, BuilderOperationRequest.select());
        when(worldEdit.clearSelection(actor)).thenReturn(OperationResult.success(0));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.clearSelection());

        assertTrue(result.success());
        assertEquals(null, engine.activeSession(actorId).orElseThrow().selection());
    }

    @Test
    void setBlocksDelegatesToWorldEditWhenSelectionIsWithinTheVolumeLimit() {
        startActiveSession();
        allow("wolbuild.tools.set");
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));
        when(worldEdit.setBlocks(actor, "stone")).thenReturn(OperationResult.success(1000));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.setBlocks("stone"));

        assertTrue(result.success());
        assertEquals("set-applied", result.reasonCode());
    }

    @Test
    void setBlocksFailsWhenNoPatternIsSupplied() {
        startActiveSession();
        allow("wolbuild.tools.set");

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.setBlocks(null));

        assertFalse(result.success());
        assertEquals("missing-pattern", result.reasonCode());
    }

    @Test
    void setBlocksRefusesASelectionLargerThanTheConfiguredLimit() {
        sessions = new BuilderSessionManager();
        engine = new BuilderEngine(sessions, authorization, worldEdit, server,
                new WolLogger(Logger.getLogger("test"), () -> false), new net.whispersoflore.wolbuild.core.ToolsConfig(10));
        startActiveSession();
        allow("wolbuild.tools.set");
        RegionBounds huge = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 99, 99, 99));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(huge));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.setBlocks("stone"));

        assertFalse(result.success());
        assertEquals("selection-too-large", result.reasonCode());
        org.mockito.Mockito.verify(worldEdit, org.mockito.Mockito.never()).setBlocks(any(), any());
    }

    @Test
    void replaceBlocksDelegatesToWorldEditWithMaskAndPattern() {
        startActiveSession();
        allow("wolbuild.tools.replace");
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));
        when(worldEdit.replaceBlocks(actor, "#solid", "stone")).thenReturn(OperationResult.success(500));

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.replaceBlocks("#solid", "stone"));

        assertTrue(result.success());
        assertEquals("replace-applied", result.reasonCode());
    }

    @Test
    void replaceBlocksFailsWhenNoMaskIsSupplied() {
        startActiveSession();
        allow("wolbuild.tools.replace");

        BuilderResult result = engine.submitOperation(actor, BuilderOperationRequest.replaceBlocks(null, "stone"));

        assertFalse(result.success());
        assertEquals("missing-mask", result.reasonCode());
    }

    // --- service isolation is covered in BuilderModuleTest ---
}
