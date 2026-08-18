package net.whispersoflore.wolbuild.pattern;

import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatternFileStoreTest {

    private File tempDataFolder() throws IOException {
        return Files.createTempDirectory("wolbuild-pattern-test").toFile();
    }

    @Test
    void loadAllReturnsEmptyWhenFileDoesNotExist() throws IOException {
        PatternFileStore store = new PatternFileStore(tempDataFolder());

        assertTrue(store.loadAll().isEmpty());
    }

    @Test
    void saveAllThenLoadAllRoundTripsRecords() throws IOException {
        PatternFileStore store = new PatternFileStore(tempDataFolder());
        PatternRecord record = new PatternRecord(UUID.randomUUID(), "Castle Wall", "Castle",
                List.of(new PatternBlock("stone_bricks", 50), new PatternBlock("cobblestone", 20),
                        new PatternBlock("mossy_cobblestone", 20), new PatternBlock("mossy_stone_bricks", 10)),
                UUID.randomUUID(), Instant.ofEpochMilli(1_700_000_000_000L));

        store.saveAll(List.of(record));
        List<PatternRecord> loaded = store.loadAll();

        assertEquals(1, loaded.size());
        PatternRecord roundTripped = loaded.get(0);
        assertEquals(record.id(), roundTripped.id());
        assertEquals(record.name(), roundTripped.name());
        assertEquals(record.category(), roundTripped.category());
        assertEquals(record.createdBy(), roundTripped.createdBy());
        assertEquals(record.createdAt(), roundTripped.createdAt());
        assertEquals(record.blocks(), roundTripped.blocks());
    }

    @Test
    void saveAllPersistsAcrossANewStoreInstance() throws IOException {
        File dataFolder = tempDataFolder();
        PatternRecord record = new PatternRecord(UUID.randomUUID(), "Stone Pat 1", "General",
                List.of(new PatternBlock("stone", 100)), null, Instant.now());
        new PatternFileStore(dataFolder).saveAll(List.of(record));

        List<PatternRecord> loaded = new PatternFileStore(dataFolder).loadAll();

        assertEquals(1, loaded.size());
        assertEquals("Stone Pat 1", loaded.get(0).name());
    }
}
