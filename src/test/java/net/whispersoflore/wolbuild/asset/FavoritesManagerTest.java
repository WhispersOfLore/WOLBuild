package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;
import net.whispersoflore.wolbuild.storage.FavoritesRepository;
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
class FavoritesManagerTest {

    @Mock
    private FavoritesRepository repository;

    private FavoritesManager manager;

    @BeforeEach
    void setUp() {
        manager = new FavoritesManager(repository);
    }

    @Test
    void addDelegatesToTheRepository() {
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();
        when(repository.add(any())).thenReturn(CompletableFuture.completedFuture(null));

        manager.add(player, "schematic", resource);

        ArgumentCaptor<FavoriteRecord> captor = ArgumentCaptor.forClass(FavoriteRecord.class);
        verify(repository).add(captor.capture());
        assertEquals(player, captor.getValue().playerId());
        assertEquals("schematic", captor.getValue().resourceType());
        assertEquals(resource, captor.getValue().resourceId());
    }

    @Test
    void removeDelegatesToTheRepository() {
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();
        when(repository.remove(player, "asset", resource)).thenReturn(CompletableFuture.completedFuture(null));

        manager.remove(player, "asset", resource);

        verify(repository).remove(player, "asset", resource);
    }

    @Test
    void listDelegatesToTheRepository() {
        UUID player = UUID.randomUUID();
        when(repository.list(player)).thenReturn(CompletableFuture.completedFuture(List.of()));

        assertEquals(List.of(), manager.list(player));
    }
}
