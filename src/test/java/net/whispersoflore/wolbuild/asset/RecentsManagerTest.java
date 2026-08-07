package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.catalog.RecentEntry;
import net.whispersoflore.wolbuild.storage.RecentsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecentsManagerTest {

    @Mock
    private RecentsRepository repository;

    private RecentsManager manager;

    @BeforeEach
    void setUp() {
        manager = new RecentsManager(repository);
    }

    @Test
    void recordDelegatesToTheRepository() {
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();
        when(repository.recordUse(any())).thenReturn(CompletableFuture.completedFuture(null));

        manager.record(player, "asset", resource);

        ArgumentCaptor<RecentEntry> captor = ArgumentCaptor.forClass(RecentEntry.class);
        verify(repository).recordUse(captor.capture());
        assertEquals(player, captor.getValue().playerId());
        assertEquals("asset", captor.getValue().resourceType());
        assertEquals(resource, captor.getValue().resourceId());
    }

    @Test
    void listDelegatesToTheRepository() {
        UUID player = UUID.randomUUID();
        when(repository.list(player, 5)).thenReturn(CompletableFuture.completedFuture(List.of()));

        assertEquals(List.of(), manager.list(player, 5));
    }

    @Test
    void clearDelegatesToTheRepository() {
        UUID player = UUID.randomUUID();
        when(repository.clear(player)).thenReturn(CompletableFuture.completedFuture(null));

        manager.clear(player);

        verify(repository).clear(player);
    }
}
