package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.schematic.SchematicDimensions;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteSchematicRepositoryTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private SqliteSchematicRepository repository() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "schematics.db"), logger());
        provider.connect(List.of(SqliteSchematicRepository.MIGRATION, SqliteSchematicRepository.ADD_PROJECT_ID_MIGRATION));
        return new SqliteSchematicRepository(provider, new File(tempDir, "payloads"));
    }

    private static SchematicRecord record(UUID owner, List<String> tags) {
        return new SchematicRecord(UUID.randomUUID(), "castle", owner, SchematicScope.PERSONAL, null,
                tags, new SchematicDimensions(10, 5, 10), "abc123", 1, Instant.now());
    }

    @Test
    void saveThenFindRoundTripsAllMetadataFields() throws ExecutionException, InterruptedException {
        SqliteSchematicRepository repository = repository();
        UUID owner = UUID.randomUUID();
        SchematicRecord record = record(owner, List.of("medieval", "stone"));
        byte[] payload = "schematic-bytes".getBytes(StandardCharsets.UTF_8);

        repository.save(record, payload).get();
        Optional<SchematicRecord> found = repository.find(record.id()).get();

        assertTrue(found.isPresent());
        SchematicRecord stored = found.get();
        assertEquals(record.id(), stored.id());
        assertEquals("castle", stored.name());
        assertEquals(owner, stored.owner());
        assertEquals(SchematicScope.PERSONAL, stored.scope());
        assertEquals(List.of("medieval", "stone"), stored.tags());
        assertEquals(new SchematicDimensions(10, 5, 10), stored.dimensions());
        assertEquals("abc123", stored.checksum());
        assertEquals(1, stored.version());
    }

    @Test
    void saveThenLoadPayloadRoundTripsTheBytes() throws ExecutionException, InterruptedException {
        SqliteSchematicRepository repository = repository();
        SchematicRecord record = record(UUID.randomUUID(), List.of());
        byte[] payload = "schematic-bytes".getBytes(StandardCharsets.UTF_8);

        repository.save(record, payload).get();
        Optional<byte[]> loaded = repository.loadPayload(record.id()).get();

        assertTrue(loaded.isPresent());
        assertArrayEquals(payload, loaded.get());
    }

    @Test
    void findIsEmptyForAnUnknownId() throws ExecutionException, InterruptedException {
        SqliteSchematicRepository repository = repository();

        assertTrue(repository.find(UUID.randomUUID()).get().isEmpty());
    }

    @Test
    void loadPayloadIsEmptyForAnUnknownId() throws ExecutionException, InterruptedException {
        SqliteSchematicRepository repository = repository();

        assertTrue(repository.loadPayload(UUID.randomUUID()).get().isEmpty());
    }

    @Test
    void listByOwnerReturnsOnlyThatOwnersSchematicsNewestFirst() throws ExecutionException, InterruptedException {
        SqliteSchematicRepository repository = repository();
        UUID owner = UUID.randomUUID();
        UUID otherOwner = UUID.randomUUID();

        SchematicRecord first = new SchematicRecord(UUID.randomUUID(), "first", owner, SchematicScope.PERSONAL, null,
                List.of(), new SchematicDimensions(1, 1, 1), "c1", 1, Instant.now());
        SchematicRecord second = new SchematicRecord(UUID.randomUUID(), "second", owner, SchematicScope.PERSONAL, null,
                List.of(), new SchematicDimensions(1, 1, 1), "c2", 1, Instant.now().plusSeconds(10));
        SchematicRecord othersRecord = record(otherOwner, List.of());

        repository.save(first, new byte[0]).get();
        repository.save(second, new byte[0]).get();
        repository.save(othersRecord, new byte[0]).get();

        List<SchematicRecord> owned = repository.listByOwner(owner).get();

        assertEquals(2, owned.size());
        assertEquals("second", owned.get(0).name());
        assertEquals("first", owned.get(1).name());
    }

    @Test
    void tagsRoundTripAsAnEmptyListWhenNoneWereGiven() throws ExecutionException, InterruptedException {
        SqliteSchematicRepository repository = repository();
        SchematicRecord record = record(UUID.randomUUID(), List.of());

        repository.save(record, new byte[0]).get();
        Optional<SchematicRecord> found = repository.find(record.id()).get();

        assertEquals(List.of(), found.orElseThrow().tags());
    }
}
