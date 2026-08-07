package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetScope;
import net.whispersoflore.wolbuild.api.catalog.Page;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteAssetRepositoryTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private SqliteAssetRepository repository() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "assets.db"), logger());
        provider.connect(List.of(SqliteAssetRepository.MIGRATION, SqliteAssetRepository.ADD_PROJECT_ID_MIGRATION));
        return new SqliteAssetRepository(provider);
    }

    private static AssetRecord record(UUID owner, String type, List<String> tags, AssetScope scope) {
        return new AssetRecord(UUID.randomUUID(), "spire", type, owner, scope, null, tags, null, 1, Instant.now());
    }

    @Test
    void saveThenFindRoundTripsAllFields() throws ExecutionException, InterruptedException {
        SqliteAssetRepository repository = repository();
        UUID owner = UUID.randomUUID();
        UUID schematicId = UUID.randomUUID();
        AssetRecord record = new AssetRecord(UUID.randomUUID(), "spire", "structure", owner, AssetScope.SERVER, null,
                List.of("medieval", "tower"), schematicId, 1, Instant.now());

        repository.save(record).get();
        Optional<AssetRecord> found = repository.find(record.id()).get();

        assertTrue(found.isPresent());
        AssetRecord stored = found.get();
        assertEquals("spire", stored.name());
        assertEquals("structure", stored.type());
        assertEquals(owner, stored.owner());
        assertEquals(AssetScope.SERVER, stored.scope());
        assertEquals(List.of("medieval", "tower"), stored.tags());
        assertEquals(schematicId, stored.linkedSchematicId());
    }

    @Test
    void findIsEmptyForAnUnknownId() throws ExecutionException, InterruptedException {
        assertTrue(repository().find(UUID.randomUUID()).get().isEmpty());
    }

    @Test
    void savedAssetWithoutALinkedSchematicRoundTripsAsNull() throws ExecutionException, InterruptedException {
        SqliteAssetRepository repository = repository();
        AssetRecord record = record(UUID.randomUUID(), "decoration", List.of(), AssetScope.PERSONAL);

        repository.save(record).get();

        assertEquals(null, repository.find(record.id()).get().orElseThrow().linkedSchematicId());
    }

    @Test
    void searchFiltersByType() throws ExecutionException, InterruptedException {
        SqliteAssetRepository repository = repository();
        UUID owner = UUID.randomUUID();
        repository.save(record(owner, "structure", List.of(), AssetScope.SERVER)).get();
        repository.save(record(owner, "decoration", List.of(), AssetScope.SERVER)).get();

        Page<AssetRecord> page = repository.search(new AssetQuery("structure", List.of(), null, null, null), 0, 10).get();

        assertEquals(1, page.items().size());
        assertEquals("structure", page.items().get(0).type());
    }

    @Test
    void searchFiltersByAllRequiredTags() throws ExecutionException, InterruptedException {
        SqliteAssetRepository repository = repository();
        UUID owner = UUID.randomUUID();
        repository.save(record(owner, "structure", List.of("medieval", "tower"), AssetScope.SERVER)).get();
        repository.save(record(owner, "structure", List.of("medieval"), AssetScope.SERVER)).get();

        Page<AssetRecord> page = repository.search(new AssetQuery(null, List.of("medieval", "tower"), null, null, null), 0, 10).get();

        assertEquals(1, page.items().size());
    }

    @Test
    void searchFiltersByScopeAndOwner() throws ExecutionException, InterruptedException {
        SqliteAssetRepository repository = repository();
        UUID owner = UUID.randomUUID();
        UUID otherOwner = UUID.randomUUID();
        repository.save(record(owner, "structure", List.of(), AssetScope.PERSONAL)).get();
        repository.save(record(otherOwner, "structure", List.of(), AssetScope.PERSONAL)).get();
        repository.save(record(owner, "structure", List.of(), AssetScope.SERVER)).get();

        Page<AssetRecord> page = repository.search(new AssetQuery(null, List.of(), AssetScope.PERSONAL, owner, null), 0, 10).get();

        assertEquals(1, page.items().size());
    }

    @Test
    void searchIsPaginatedAndReportsTotalCount() throws ExecutionException, InterruptedException {
        SqliteAssetRepository repository = repository();
        UUID owner = UUID.randomUUID();
        for (int i = 0; i < 5; i++) {
            repository.save(record(owner, "structure", List.of(), AssetScope.SERVER)).get();
        }

        Page<AssetRecord> firstPage = repository.search(AssetQuery.all(), 0, 2).get();
        Page<AssetRecord> secondPage = repository.search(AssetQuery.all(), 1, 2).get();

        assertEquals(2, firstPage.items().size());
        assertEquals(5, firstPage.totalCount());
        assertEquals(3, firstPage.totalPages());
        assertTrue(firstPage.hasNext());
        assertEquals(2, secondPage.items().size());
    }
}
