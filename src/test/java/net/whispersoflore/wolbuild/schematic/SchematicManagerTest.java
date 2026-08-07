package net.whispersoflore.wolbuild.schematic;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.schematic.CommitPlacementResult;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SchematicDimensions;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.OperationResult;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.SchematicRepository;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchematicManagerTest {

    @Mock
    private WorldEditService worldEdit;
    @Mock
    private AuthorizationService authorization;
    @Mock
    private SchematicRepository repository;
    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;
    @Mock
    private Player player;

    private final UUID playerId = UUID.randomUUID();
    private SchematicManager manager;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        manager = new SchematicManager(worldEdit, authorization, repository, new PendingPlacementTracker(),
                server, new WolLogger(Logger.getLogger("test"), () -> false));
    }

    private void allow(String permission) {
        lenient().when(authorization.authorize(eq(new AuthorizationRequest(playerId, permission))))
                .thenReturn(AuthorizationDecision.allow("granted"));
    }

    private void deny(String permission) {
        when(authorization.authorize(eq(new AuthorizationRequest(playerId, permission))))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
    }

    private static RegionBounds selectionBounds() {
        return new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 4, 9));
    }

    // --- permission checks ---

    @Test
    void saveFailsWhenPermissionIsDenied() {
        deny("wolbuild.schematics.save");

        SaveSchematicResult result = manager.save(player, new SaveSchematicRequest("castle", SchematicScope.PERSONAL, List.of(), null));

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
    }

    @Test
    void loadFailsWhenPermissionIsDenied() {
        deny("wolbuild.schematics.load");

        LoadSchematicResult result = manager.load(player, new LoadSchematicRequest(UUID.randomUUID(), new BlockPosition("world", 0, 64, 0)));

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
    }

    @Test
    void confirmFailsWhenPermissionIsDenied() {
        deny("wolbuild.preview.confirm");

        CommitPlacementResult result = manager.confirm(player, UUID.randomUUID());

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
    }

    // --- metadata validation ---

    @Test
    void saveFailsWithABlankName() {
        allow("wolbuild.schematics.save");

        SaveSchematicResult result = manager.save(player, new SaveSchematicRequest("   ", SchematicScope.PERSONAL, List.of(), null));

        assertFalse(result.success());
        assertEquals("invalid-name", result.reasonCode());
    }

    @Test
    void saveFailsWithANullName() {
        allow("wolbuild.schematics.save");

        SaveSchematicResult result = manager.save(player, new SaveSchematicRequest(null, SchematicScope.PERSONAL, List.of(), null));

        assertFalse(result.success());
        assertEquals("invalid-name", result.reasonCode());
    }

    // --- invalid selections ---

    @Test
    void saveFailsWhenNoSelectionIsDefined() {
        allow("wolbuild.schematics.save");
        when(worldEdit.currentSelection(player)).thenReturn(Optional.empty());

        SaveSchematicResult result = manager.save(player, new SaveSchematicRequest("castle", SchematicScope.PERSONAL, List.of(), null));

        assertFalse(result.success());
        assertEquals("no-selection", result.reasonCode());
    }

    @Test
    void saveFailsWhenCaptureFails() {
        allow("wolbuild.schematics.save");
        when(worldEdit.currentSelection(player)).thenReturn(Optional.of(selectionBounds()));
        when(worldEdit.captureSelectionAsSchematic(player)).thenReturn(Optional.empty());

        SaveSchematicResult result = manager.save(player, new SaveSchematicRequest("castle", SchematicScope.PERSONAL, List.of(), null));

        assertFalse(result.success());
        assertEquals("capture-failed", result.reasonCode());
        verify(repository, never()).save(any(), any());
    }

    // --- storage ---

    @Test
    void saveStoresTheCapturedRecordAndPayload() {
        allow("wolbuild.schematics.save");
        when(worldEdit.currentSelection(player)).thenReturn(Optional.of(selectionBounds()));
        byte[] payload = {1, 2, 3};
        when(worldEdit.captureSelectionAsSchematic(player)).thenReturn(Optional.of(payload));
        when(repository.save(any(), eq(payload))).thenReturn(CompletableFuture.completedFuture(null));

        SaveSchematicResult result = manager.save(player, new SaveSchematicRequest("castle", SchematicScope.SERVER, List.of("medieval"), null));

        assertTrue(result.success());
        SchematicRecord record = result.record();
        assertEquals("castle", record.name());
        assertEquals(playerId, record.owner());
        assertEquals(SchematicScope.SERVER, record.scope());
        assertEquals(List.of("medieval"), record.tags());
        assertEquals(new SchematicDimensions(10, 5, 10), record.dimensions());
        assertEquals(1, record.version());
        verify(repository).save(record, payload);
    }

    @Test
    void saveFailsWhenStorageThrows() {
        allow("wolbuild.schematics.save");
        when(worldEdit.currentSelection(player)).thenReturn(Optional.of(selectionBounds()));
        when(worldEdit.captureSelectionAsSchematic(player)).thenReturn(Optional.of(new byte[] {1}));
        CompletableFuture<Void> failed = new CompletableFuture<>();
        failed.completeExceptionally(new RuntimeException("disk full"));
        when(repository.save(any(), any())).thenReturn(failed);

        SaveSchematicResult result = manager.save(player, new SaveSchematicRequest("castle", SchematicScope.PERSONAL, List.of(), null));

        assertFalse(result.success());
        assertEquals("storage-failed", result.reasonCode());
    }

    @Test
    void getDelegatesToTheRepository() {
        UUID id = UUID.randomUUID();
        SchematicRecord record = new SchematicRecord(id, "castle", playerId, SchematicScope.PERSONAL, null,
                List.of(), new SchematicDimensions(1, 1, 1), "c", 1, Instant.now());
        when(repository.find(id)).thenReturn(CompletableFuture.completedFuture(Optional.of(record)));

        assertEquals(Optional.of(record), manager.get(id));
    }

    @Test
    void listByOwnerDelegatesToTheRepository() {
        when(repository.listByOwner(playerId)).thenReturn(CompletableFuture.completedFuture(List.of()));

        assertEquals(List.of(), manager.listByOwner(playerId));
    }

    // --- service lifecycle: save -> load -> confirm, and cancel ---

    @Test
    void loadFailsWhenTheSchematicIsNotFound() {
        allow("wolbuild.schematics.load");
        UUID id = UUID.randomUUID();
        when(repository.find(id)).thenReturn(CompletableFuture.completedFuture(Optional.empty()));

        LoadSchematicResult result = manager.load(player, new LoadSchematicRequest(id, new BlockPosition("world", 0, 64, 0)));

        assertFalse(result.success());
        assertEquals("not-found", result.reasonCode());
    }

    @Test
    void loadFailsWhenNoTargetIsSupplied() {
        allow("wolbuild.schematics.load");

        LoadSchematicResult result = manager.load(player, new LoadSchematicRequest(UUID.randomUUID(), null));

        assertFalse(result.success());
        assertEquals("missing-target", result.reasonCode());
    }

    @Test
    void fullLifecycleSaveThenLoadThenConfirmCommitsExactlyOncePasteIsCalled() {
        allow("wolbuild.schematics.save");
        allow("wolbuild.schematics.load");
        allow("wolbuild.preview.confirm");

        // save
        when(worldEdit.currentSelection(player)).thenReturn(Optional.of(selectionBounds()));
        byte[] payload = {9, 9, 9};
        when(worldEdit.captureSelectionAsSchematic(player)).thenReturn(Optional.of(payload));
        when(repository.save(any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        SaveSchematicResult saved = manager.save(player, new SaveSchematicRequest("castle", SchematicScope.PERSONAL, List.of(), null));
        assertTrue(saved.success());
        SchematicRecord record = saved.record();

        // load
        when(repository.find(record.id())).thenReturn(CompletableFuture.completedFuture(Optional.of(record)));
        when(repository.loadPayload(record.id())).thenReturn(CompletableFuture.completedFuture(Optional.of(payload)));
        when(worldEdit.loadSchematicIntoClipboard(player, payload)).thenReturn(OperationResult.success(500));
        BlockPosition target = new BlockPosition("world", 100, 64, 100);
        LoadSchematicResult loaded = manager.load(player, new LoadSchematicRequest(record.id(), target));
        assertTrue(loaded.success());
        UUID placementId = loaded.placement().placementId();

        // paste must never have been called yet
        verify(worldEdit, never()).paste(any(), any());

        // confirm
        when(worldEdit.paste(eq(player), any())).thenReturn(OperationResult.success(500));
        CommitPlacementResult committed = manager.confirm(player, placementId);

        assertTrue(committed.success());
        assertEquals(500, committed.affectedBlocks());
        verify(worldEdit, org.mockito.Mockito.times(1)).paste(any(), any());

        // confirming again fails: the placement was consumed
        CommitPlacementResult secondConfirm = manager.confirm(player, placementId);
        assertFalse(secondConfirm.success());
        assertEquals("no-such-placement", secondConfirm.reasonCode());
    }

    @Test
    void confirmFailsForAnUnknownPlacement() {
        allow("wolbuild.preview.confirm");

        CommitPlacementResult result = manager.confirm(player, UUID.randomUUID());

        assertFalse(result.success());
        assertEquals("no-such-placement", result.reasonCode());
    }

    @Test
    void confirmFailsWhenThePlacementBelongsToAnotherPlayer() {
        allow("wolbuild.schematics.load");
        allow("wolbuild.preview.confirm");
        UUID schematicId = UUID.randomUUID();
        SchematicRecord record = new SchematicRecord(schematicId, "castle", playerId, SchematicScope.PERSONAL, null,
                List.of(), new SchematicDimensions(1, 1, 1), "c", 1, Instant.now());
        when(repository.find(schematicId)).thenReturn(CompletableFuture.completedFuture(Optional.of(record)));
        when(repository.loadPayload(schematicId)).thenReturn(CompletableFuture.completedFuture(Optional.of(new byte[] {1})));
        when(worldEdit.loadSchematicIntoClipboard(eq(player), any())).thenReturn(OperationResult.success(1));
        LoadSchematicResult loaded = manager.load(player, new LoadSchematicRequest(schematicId, new BlockPosition("world", 0, 64, 0)));
        UUID placementId = loaded.placement().placementId();

        Player otherPlayer = org.mockito.Mockito.mock(Player.class);
        UUID otherPlayerId = UUID.randomUUID();
        when(otherPlayer.getUniqueId()).thenReturn(otherPlayerId);
        when(authorization.authorize(eq(new AuthorizationRequest(otherPlayerId, "wolbuild.preview.confirm"))))
                .thenReturn(AuthorizationDecision.allow("granted"));

        CommitPlacementResult result = manager.confirm(otherPlayer, placementId);

        assertFalse(result.success());
        assertEquals("not-owner", result.reasonCode());
    }

    @Test
    void cancelRemovesAPendingPlacementWithoutCallingPaste() {
        allow("wolbuild.schematics.load");
        UUID schematicId = UUID.randomUUID();
        SchematicRecord record = new SchematicRecord(schematicId, "castle", playerId, SchematicScope.PERSONAL, null,
                List.of(), new SchematicDimensions(1, 1, 1), "c", 1, Instant.now());
        when(repository.find(schematicId)).thenReturn(CompletableFuture.completedFuture(Optional.of(record)));
        when(repository.loadPayload(schematicId)).thenReturn(CompletableFuture.completedFuture(Optional.of(new byte[] {1})));
        when(worldEdit.loadSchematicIntoClipboard(eq(player), any())).thenReturn(OperationResult.success(1));
        LoadSchematicResult loaded = manager.load(player, new LoadSchematicRequest(schematicId, new BlockPosition("world", 0, 64, 0)));
        UUID placementId = loaded.placement().placementId();

        manager.cancel(placementId);

        allow("wolbuild.preview.confirm");
        CommitPlacementResult result = manager.confirm(player, placementId);
        assertFalse(result.success());
        assertEquals("no-such-placement", result.reasonCode());
        verify(worldEdit, never()).paste(any(), any());
    }
}
