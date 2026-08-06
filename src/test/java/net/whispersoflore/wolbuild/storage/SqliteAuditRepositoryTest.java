package net.whispersoflore.wolbuild.storage;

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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteAuditRepositoryTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private SqliteAuditRepository repository() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "audit.db"), logger());
        provider.connect(List.of(SqliteAuditRepository.MIGRATION));
        return new SqliteAuditRepository(provider);
    }

    @Test
    void recordThenRecentRoundTripsAllFields() throws ExecutionException, InterruptedException {
        SqliteAuditRepository repository = repository();
        UUID actor = UUID.randomUUID();
        AuditRecord record = AuditRecord.of(actor, "wolbuild.builder.mode", false, "base-permission-denied");

        repository.record(record).get();
        List<AuditRecord> recent = repository.recent(10).get();

        assertEquals(1, recent.size());
        AuditRecord stored = recent.get(0);
        assertTrue(stored.id() > 0);
        assertEquals(actor, stored.actorId());
        assertEquals("wolbuild.builder.mode", stored.action());
        assertFalse(stored.allowed());
        assertEquals("base-permission-denied", stored.reason());
    }

    @Test
    void recentReturnsNewestFirstAndRespectsLimit() throws ExecutionException, InterruptedException {
        SqliteAuditRepository repository = repository();
        UUID actor = UUID.randomUUID();
        for (int i = 0; i < 5; i++) {
            repository.record(new AuditRecord(0, Instant.now().plusSeconds(i), actor, "action-" + i, true, null)).get();
        }

        List<AuditRecord> recent = repository.recent(2).get();

        assertEquals(2, recent.size());
        assertEquals("action-4", recent.get(0).action());
        assertEquals("action-3", recent.get(1).action());
    }

    @Test
    void recordWithNullActorIsStoredAndReadBackAsEmpty() throws ExecutionException, InterruptedException {
        SqliteAuditRepository repository = repository();

        repository.record(AuditRecord.of(null, "system.startup", true, null)).get();
        List<AuditRecord> recent = repository.recent(10).get();

        assertEquals(1, recent.size());
        assertEquals(null, recent.get(0).actorId());
    }
}
