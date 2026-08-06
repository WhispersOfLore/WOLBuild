package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.core.WolLogger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteDatabaseProviderTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private record CountingMigration(int version, AtomicInteger applyCount) implements Migration {
        @Override
        public void apply(Connection connection) throws SQLException {
            applyCount.incrementAndGet();
            try (Statement statement = connection.createStatement()) {
                statement.execute("CREATE TABLE IF NOT EXISTS marker_v" + version + " (id INTEGER)");
            }
        }
    }

    @Test
    void isNotConnectedBeforeConnect() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "test.db"), logger());

        assertFalse(provider.isConnected());
        assertEquals(0, provider.schemaVersion());
    }

    @Test
    void connectAppliesMigrationsInAscendingVersionOrderRegardlessOfListOrder() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "test.db"), logger());
        AtomicInteger v1Count = new AtomicInteger();
        AtomicInteger v2Count = new AtomicInteger();

        provider.connect(List.of(new CountingMigration(2, v2Count), new CountingMigration(1, v1Count)));

        assertTrue(provider.isConnected());
        assertEquals(2, provider.schemaVersion());
        assertEquals(1, v1Count.get());
        assertEquals(1, v2Count.get());

        provider.close();
    }

    @Test
    void reconnectingSkipsAlreadyAppliedMigrations() {
        File dbFile = new File(tempDir, "test.db");
        AtomicInteger firstRunCount = new AtomicInteger();
        SqliteDatabaseProvider first = new SqliteDatabaseProvider(dbFile, logger());
        first.connect(List.of(new CountingMigration(1, firstRunCount)));
        first.close();

        AtomicInteger secondRunCount = new AtomicInteger();
        SqliteDatabaseProvider second = new SqliteDatabaseProvider(dbFile, logger());
        second.connect(List.of(new CountingMigration(1, secondRunCount)));

        assertEquals(1, second.schemaVersion());
        assertEquals(1, firstRunCount.get());
        assertEquals(0, secondRunCount.get(), "already-applied migration must not run again");

        second.close();
    }

    @Test
    void executeRunsWorkAgainstTheConnectionAndReturnsTheResult() throws ExecutionException, InterruptedException {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "test.db"), logger());
        provider.connect(List.of());

        Integer result = provider.execute(connection -> {
            try (Statement statement = connection.createStatement();
                 ResultSet rs = statement.executeQuery("SELECT 21 * 2")) {
                rs.next();
                return rs.getInt(1);
            }
        }).get();

        assertEquals(42, result);
        provider.close();
    }

    @Test
    void closeNeverThrowsEvenWhenNeverConnected() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "test.db"), logger());

        assertDoesNotThrow(provider::close);
    }

    @Test
    void isConnectedIsFalseAfterClose() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "test.db"), logger());
        provider.connect(List.of());
        assertTrue(provider.isConnected());

        provider.close();

        assertFalse(provider.isConnected());
    }
}
