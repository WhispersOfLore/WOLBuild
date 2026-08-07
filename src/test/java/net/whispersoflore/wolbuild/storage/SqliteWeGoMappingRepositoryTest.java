package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.wego.MappingAuthorityMode;
import net.whispersoflore.wolbuild.api.wego.WeGoMapping;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteWeGoMappingRepositoryTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private SqliteWeGoMappingRepository repository() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "wego.db"), logger());
        provider.connect(List.of(SqliteWeGoMappingRepository.MIGRATION));
        return new SqliteWeGoMappingRepository(provider);
    }

    private static WeGoMapping mapping(UUID localId) {
        return new WeGoMapping(UUID.randomUUID(), "role", "wego-role-42", "project", localId,
                MappingAuthorityMode.LOCAL, Instant.now());
    }

    @Test
    void saveThenFindByExternalRoundTripsAllFields() throws ExecutionException, InterruptedException {
        SqliteWeGoMappingRepository repository = repository();
        UUID localId = UUID.randomUUID();
        WeGoMapping mapping = mapping(localId);

        repository.save(mapping).get();
        Optional<WeGoMapping> found = repository.findByExternal("role", "wego-role-42").get();

        assertTrue(found.isPresent());
        assertEquals(mapping.id(), found.get().id());
        assertEquals("project", found.get().localType());
        assertEquals(localId, found.get().localId());
        assertEquals(MappingAuthorityMode.LOCAL, found.get().authorityMode());
    }

    @Test
    void findByExternalIsEmptyForAnUnknownIdentity() throws ExecutionException, InterruptedException {
        assertTrue(repository().findByExternal("role", "does-not-exist").get().isEmpty());
    }

    @Test
    void savingADuplicateExternalIdentityFails() throws ExecutionException, InterruptedException {
        SqliteWeGoMappingRepository repository = repository();
        repository.save(mapping(UUID.randomUUID())).get();

        assertThrows(ExecutionException.class, () -> repository.save(mapping(UUID.randomUUID())).get());
    }

    @Test
    void removeDeletesTheMapping() throws ExecutionException, InterruptedException {
        SqliteWeGoMappingRepository repository = repository();
        WeGoMapping mapping = mapping(UUID.randomUUID());
        repository.save(mapping).get();

        repository.remove(mapping.id()).get();

        assertTrue(repository.findByExternal("role", "wego-role-42").get().isEmpty());
    }

    @Test
    void listReturnsEveryMapping() throws ExecutionException, InterruptedException {
        SqliteWeGoMappingRepository repository = repository();
        repository.save(mapping(UUID.randomUUID())).get();
        repository.save(new WeGoMapping(UUID.randomUUID(), "team", "wego-team-7", "project", UUID.randomUUID(),
                MappingAuthorityMode.EXTERNAL, Instant.now())).get();

        List<WeGoMapping> mappings = repository.list().get();

        assertEquals(2, mappings.size());
    }
}
