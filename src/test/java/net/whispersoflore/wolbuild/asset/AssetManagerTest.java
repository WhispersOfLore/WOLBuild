package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetScope;
import net.whispersoflore.wolbuild.api.asset.SaveAssetRequest;
import net.whispersoflore.wolbuild.api.asset.SaveAssetResult;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.catalog.Page;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.AssetRepository;
import org.bukkit.entity.Player;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssetManagerTest {

    @Mock
    private AuthorizationService authorization;
    @Mock
    private AssetRepository repository;
    @Mock
    private Player player;

    private final UUID playerId = UUID.randomUUID();
    private AssetManager manager;

    @BeforeEach
    void setUp() {
        manager = new AssetManager(authorization, repository, new WolLogger(Logger.getLogger("test"), () -> false));
    }

    private void allow() {
        when(authorization.authorize(eq(new AuthorizationRequest(playerId, "wolbuild.assets.manage"))))
                .thenReturn(AuthorizationDecision.allow("granted"));
    }

    private void deny() {
        when(authorization.authorize(eq(new AuthorizationRequest(playerId, "wolbuild.assets.manage"))))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
    }

    // --- permission checks ---

    @Test
    void saveFailsWhenPermissionIsDenied() {
        when(player.getUniqueId()).thenReturn(playerId);
        deny();

        SaveAssetResult result = manager.save(player, new SaveAssetRequest("spire", "structure", AssetScope.SERVER, List.of(), null, null));

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
        verify(repository, never()).save(any());
    }

    // --- metadata validation ---

    @Test
    void saveFailsWithABlankName() {
        when(player.getUniqueId()).thenReturn(playerId);
        allow();

        SaveAssetResult result = manager.save(player, new SaveAssetRequest("  ", "structure", AssetScope.SERVER, List.of(), null, null));

        assertFalse(result.success());
        assertEquals("invalid-name", result.reasonCode());
    }

    @Test
    void saveFailsWithABlankType() {
        when(player.getUniqueId()).thenReturn(playerId);
        allow();

        SaveAssetResult result = manager.save(player, new SaveAssetRequest("spire", "  ", AssetScope.SERVER, List.of(), null, null));

        assertFalse(result.success());
        assertEquals("invalid-type", result.reasonCode());
    }

    // --- storage / service lifecycle ---

    @Test
    void saveStoresTheRecordIncludingTheSchematicLink() {
        when(player.getUniqueId()).thenReturn(playerId);
        allow();
        when(repository.save(any())).thenReturn(CompletableFuture.completedFuture(null));
        UUID schematicId = UUID.randomUUID();

        SaveAssetResult result = manager.save(player,
                new SaveAssetRequest("spire", "structure", AssetScope.SERVER, List.of("medieval"), schematicId, null));

        assertTrue(result.success());
        AssetRecord record = result.record();
        assertEquals("spire", record.name());
        assertEquals(playerId, record.owner());
        assertEquals(schematicId, record.linkedSchematicId());
        verify(repository).save(record);
    }

    @Test
    void saveFailsWhenStorageThrows() {
        when(player.getUniqueId()).thenReturn(playerId);
        allow();
        CompletableFuture<Void> failed = new CompletableFuture<>();
        failed.completeExceptionally(new RuntimeException("disk full"));
        when(repository.save(any())).thenReturn(failed);

        SaveAssetResult result = manager.save(player, new SaveAssetRequest("spire", "structure", AssetScope.SERVER, List.of(), null, null));

        assertFalse(result.success());
        assertEquals("storage-failed", result.reasonCode());
    }

    @Test
    void getDelegatesToTheRepository() {
        UUID id = UUID.randomUUID();
        AssetRecord record = new AssetRecord(id, "spire", "structure", playerId, AssetScope.SERVER, null, List.of(), null, 1, Instant.now());
        when(repository.find(id)).thenReturn(CompletableFuture.completedFuture(Optional.of(record)));

        assertEquals(Optional.of(record), manager.get(id));
    }

    @Test
    void searchDelegatesToTheRepository() {
        Page<AssetRecord> page = new Page<>(List.of(), 0, 10, 0);
        when(repository.search(AssetQuery.all(), 0, 10)).thenReturn(CompletableFuture.completedFuture(page));

        assertEquals(page, manager.search(AssetQuery.all(), 0, 10));
    }
}
