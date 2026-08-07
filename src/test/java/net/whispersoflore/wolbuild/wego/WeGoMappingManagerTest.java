package net.whispersoflore.wolbuild.wego;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.wego.DefineMappingRequest;
import net.whispersoflore.wolbuild.api.wego.MappingAuthorityMode;
import net.whispersoflore.wolbuild.api.wego.MappingResult;
import net.whispersoflore.wolbuild.api.wego.WeGoMapping;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.WeGoMappingRepository;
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
class WeGoMappingManagerTest {

    @Mock
    private AuthorizationService authorization;
    @Mock
    private WeGoMappingRepository repository;
    @Mock
    private Player player;

    private final UUID playerId = UUID.randomUUID();
    private WeGoMappingManager manager;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        manager = new WeGoMappingManager(authorization, repository, new WolLogger(java.util.logging.Logger.getLogger("test"), () -> false));
    }

    private void allow() {
        lenient().when(authorization.authorize(eq(new AuthorizationRequest(playerId, "wolbuild.admin"))))
                .thenReturn(AuthorizationDecision.allow("granted"));
    }

    private void deny() {
        when(authorization.authorize(eq(new AuthorizationRequest(playerId, "wolbuild.admin"))))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
    }

    // --- permission checks (every method requires wolbuild.admin) ---

    @Test
    void defineFailsWhenPermissionIsDenied() {
        deny();

        MappingResult result = manager.define(player, new DefineMappingRequest("role", "ext-1", "project", UUID.randomUUID(), null));

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
        verify(repository, never()).save(any());
    }

    @Test
    void removeFailsWhenPermissionIsDenied() {
        deny();

        MappingResult result = manager.remove(player, UUID.randomUUID());

        assertFalse(result.success());
        verify(repository, never()).remove(any());
    }

    @Test
    void resolveByExternalReturnsEmptyWhenPermissionIsDenied() {
        deny();

        assertTrue(manager.resolveByExternal(player, "role", "ext-1").isEmpty());
        verify(repository, never()).findByExternal(any(), any());
    }

    @Test
    void listReturnsEmptyWhenPermissionIsDenied() {
        deny();

        assertTrue(manager.list(player).isEmpty());
        verify(repository, never()).list();
    }

    // --- metadata validation ---

    @Test
    void defineFailsWithABlankExternalType() {
        allow();

        MappingResult result = manager.define(player, new DefineMappingRequest(" ", "ext-1", "project", UUID.randomUUID(), null));

        assertFalse(result.success());
        assertEquals("invalid-external-identity", result.reasonCode());
    }

    @Test
    void defineFailsWithANullLocalId() {
        allow();

        MappingResult result = manager.define(player, new DefineMappingRequest("role", "ext-1", "project", null, null));

        assertFalse(result.success());
        assertEquals("invalid-local-identity", result.reasonCode());
    }

    @Test
    void defineFailsWhenAMappingAlreadyExistsForTheExternalIdentity() {
        allow();
        WeGoMapping existing = new WeGoMapping(UUID.randomUUID(), "role", "ext-1", "project", UUID.randomUUID(),
                MappingAuthorityMode.LOCAL, Instant.now());
        when(repository.findByExternal("role", "ext-1")).thenReturn(CompletableFuture.completedFuture(Optional.of(existing)));

        MappingResult result = manager.define(player, new DefineMappingRequest("role", "ext-1", "project", UUID.randomUUID(), null));

        assertFalse(result.success());
        assertEquals("mapping-exists", result.reasonCode());
        verify(repository, never()).save(any());
    }

    // --- storage / defaults ---

    @Test
    void defineDefaultsAuthorityModeToLocalAndStoresTheMapping() {
        allow();
        when(repository.findByExternal("role", "ext-1")).thenReturn(CompletableFuture.completedFuture(Optional.empty()));
        when(repository.save(any())).thenReturn(CompletableFuture.completedFuture(null));
        UUID localId = UUID.randomUUID();

        MappingResult result = manager.define(player, new DefineMappingRequest("role", "ext-1", "project", localId, null));

        assertTrue(result.success());
        assertEquals(MappingAuthorityMode.LOCAL, result.mapping().authorityMode());
        assertEquals(localId, result.mapping().localId());
        verify(repository).save(result.mapping());
    }

    @Test
    void defineHonorsAnExplicitAuthorityMode() {
        allow();
        when(repository.findByExternal("role", "ext-1")).thenReturn(CompletableFuture.completedFuture(Optional.empty()));
        when(repository.save(any())).thenReturn(CompletableFuture.completedFuture(null));

        MappingResult result = manager.define(player,
                new DefineMappingRequest("role", "ext-1", "project", UUID.randomUUID(), MappingAuthorityMode.EXTERNAL));

        assertTrue(result.success());
        assertEquals(MappingAuthorityMode.EXTERNAL, result.mapping().authorityMode());
    }

    @Test
    void defineFailsWhenStorageThrows() {
        allow();
        when(repository.findByExternal("role", "ext-1")).thenReturn(CompletableFuture.completedFuture(Optional.empty()));
        CompletableFuture<Void> failed = new CompletableFuture<>();
        failed.completeExceptionally(new RuntimeException("disk full"));
        when(repository.save(any())).thenReturn(failed);

        MappingResult result = manager.define(player, new DefineMappingRequest("role", "ext-1", "project", UUID.randomUUID(), null));

        assertFalse(result.success());
        assertEquals("storage-failed", result.reasonCode());
    }

    @Test
    void removeDelegatesToTheRepository() {
        allow();
        UUID mappingId = UUID.randomUUID();
        when(repository.remove(mappingId)).thenReturn(CompletableFuture.completedFuture(null));

        MappingResult result = manager.remove(player, mappingId);

        assertTrue(result.success());
        assertEquals("mapping-removed", result.reasonCode());
        verify(repository).remove(mappingId);
    }

    @Test
    void resolveByExternalDelegatesToTheRepositoryWhenAllowed() {
        allow();
        WeGoMapping mapping = new WeGoMapping(UUID.randomUUID(), "role", "ext-1", "project", UUID.randomUUID(),
                MappingAuthorityMode.LOCAL, Instant.now());
        when(repository.findByExternal("role", "ext-1")).thenReturn(CompletableFuture.completedFuture(Optional.of(mapping)));

        assertEquals(Optional.of(mapping), manager.resolveByExternal(player, "role", "ext-1"));
    }

    @Test
    void listDelegatesToTheRepositoryWhenAllowed() {
        allow();
        when(repository.list()).thenReturn(CompletableFuture.completedFuture(List.of()));

        assertTrue(manager.list(player).isEmpty());
        verify(repository).list();
    }
}
