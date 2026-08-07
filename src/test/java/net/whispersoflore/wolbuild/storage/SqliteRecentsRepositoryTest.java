package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.catalog.RecentEntry;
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

class SqliteRecentsRepositoryTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private SqliteRecentsRepository repository() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "recents.db"), logger());
        provider.connect(List.of(SqliteRecentsRepository.MIGRATION));
        return new SqliteRecentsRepository(provider);
    }

    @Test
    void recordUseThenListRoundTrips() throws ExecutionException, InterruptedException {
        SqliteRecentsRepository repository = repository();
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();

        repository.recordUse(new RecentEntry(player, "schematic", resource, Instant.now())).get();
        List<RecentEntry> recents = repository.list(player, 10).get();

        assertEquals(1, recents.size());
        assertEquals(resource, recents.get(0).resourceId());
    }

    @Test
    void reusingAResourceUpdatesItsTimestampInPlaceRatherThanDuplicating() throws ExecutionException, InterruptedException {
        SqliteRecentsRepository repository = repository();
        UUID player = UUID.randomUUID();
        UUID resource = UUID.randomUUID();
        repository.recordUse(new RecentEntry(player, "schematic", resource, Instant.now())).get();

        Instant later = Instant.now().plusSeconds(60);
        repository.recordUse(new RecentEntry(player, "schematic", resource, later)).get();

        List<RecentEntry> recents = repository.list(player, 10).get();
        assertEquals(1, recents.size());
        assertEquals(later.toEpochMilli(), recents.get(0).lastUsedAt().toEpochMilli());
    }

    @Test
    void listReturnsNewestFirstAndRespectsLimit() throws ExecutionException, InterruptedException {
        SqliteRecentsRepository repository = repository();
        UUID player = UUID.randomUUID();
        for (int i = 0; i < 5; i++) {
            repository.recordUse(new RecentEntry(player, "schematic", UUID.randomUUID(), Instant.now().plusSeconds(i))).get();
        }

        List<RecentEntry> recents = repository.list(player, 2).get();

        assertEquals(2, recents.size());
        assertTrue(recents.get(0).lastUsedAt().isAfter(recents.get(1).lastUsedAt()));
    }

    @Test
    void clearRemovesEveryEntryForThatPlayer() throws ExecutionException, InterruptedException {
        SqliteRecentsRepository repository = repository();
        UUID player = UUID.randomUUID();
        repository.recordUse(new RecentEntry(player, "schematic", UUID.randomUUID(), Instant.now())).get();

        repository.clear(player).get();

        assertTrue(repository.list(player, 10).get().isEmpty());
    }
}
