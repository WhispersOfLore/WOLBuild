package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteFavoritesRepositoryTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private SqliteFavoritesRepository repository() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "favorites.db"), logger());
        provider.connect(List.of(SqliteFavoritesRepository.MIGRATION));
        return new SqliteFavoritesRepository(provider);
    }

    @Test
    void addThenListRoundTrips() throws ExecutionException, InterruptedException {
        SqliteFavoritesRepository repository = repository();
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();

        repository.add(new FavoriteRecord(player, "schematic", resource, Instant.now())).get();
        List<FavoriteRecord> favorites = repository.list(player).get();

        assertEquals(1, favorites.size());
        assertEquals("schematic", favorites.get(0).resourceType());
        assertEquals(resource, favorites.get(0).resourceId());
    }

    @Test
    void addingTheSameFavoriteTwiceDoesNotDuplicate() throws ExecutionException, InterruptedException {
        SqliteFavoritesRepository repository = repository();
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();

        repository.add(new FavoriteRecord(player, "asset", resource, Instant.now())).get();
        repository.add(new FavoriteRecord(player, "asset", resource, Instant.now())).get();

        assertEquals(1, repository.list(player).get().size());
    }

    @Test
    void removeDeletesTheFavorite() throws ExecutionException, InterruptedException {
        SqliteFavoritesRepository repository = repository();
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();
        repository.add(new FavoriteRecord(player, "asset", resource, Instant.now())).get();

        repository.remove(player, "asset", resource).get();

        assertTrue(repository.list(player).get().isEmpty());
    }

    @Test
    void listOnlyReturnsThatPlayersFavorites() throws ExecutionException, InterruptedException {
        SqliteFavoritesRepository repository = repository();
        UUID player = UUID.randomUUID();
        UUID otherPlayer = UUID.randomUUID();
        repository.add(new FavoriteRecord(player, "asset", UUID.randomUUID(), Instant.now())).get();
        repository.add(new FavoriteRecord(otherPlayer, "asset", UUID.randomUUID(), Instant.now())).get();

        assertEquals(1, repository.list(player).get().size());
    }
}
