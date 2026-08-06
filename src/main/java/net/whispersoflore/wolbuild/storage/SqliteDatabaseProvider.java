package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.core.WolLogger;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SQLite-backed {@link DatabaseProvider} (ADR-008, docs/ARCHITECTURE_REVIEW.md
 * "Storage recommendation": SQLite is the initial standalone default).
 * SQLite allows only one writer at a time, so all connection access -- reads
 * and writes alike -- is confined to a single dedicated thread rather than a
 * pool, avoiding {@code SQLITE_BUSY} lock contention entirely instead of
 * retrying around it.
 */
public final class SqliteDatabaseProvider implements DatabaseProvider {

    private final File databaseFile;
    private final WolLogger logger;
    private final ExecutorService executor;
    private volatile Connection connection;
    private volatile int schemaVersion = 0;

    public SqliteDatabaseProvider(File databaseFile, WolLogger logger) {
        this.databaseFile = databaseFile;
        this.logger = logger;
        AtomicInteger threadCount = new AtomicInteger();
        this.executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "WOLBuild-Storage-" + threadCount.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
    }

    @Override
    public void connect(List<Migration> migrations) throws StorageException {
        try {
            File parent = databaseFile.getAbsoluteFile().getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
            connection.setAutoCommit(true);
            migrate(migrations);
        } catch (SQLException e) {
            throw new StorageException("Failed to connect to SQLite database at " + databaseFile, e);
        }
    }

    private void migrate(List<Migration> migrations) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS schema_version (version INTEGER NOT NULL)");
        }

        int current = readVersion();
        List<Migration> ordered = migrations.stream()
                .sorted(Comparator.comparingInt(Migration::version))
                .toList();

        for (Migration migration : ordered) {
            if (migration.version() <= current) {
                continue;
            }
            migration.apply(connection);
            writeVersion(migration.version());
            current = migration.version();
            logger.info("Applied database migration to schema version " + current);
        }
        schemaVersion = current;
    }

    private int readVersion() throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT MAX(version) FROM schema_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void writeVersion(int version) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO schema_version (version) VALUES (?)")) {
            ps.setInt(1, version);
            ps.executeUpdate();
        }
    }

    @Override
    public <T> CompletableFuture<T> execute(SqlWork<T> work) {
        CompletableFuture<T> future = new CompletableFuture<>();
        executor.execute(() -> {
            try {
                future.complete(work.run(connection));
            } catch (SQLException e) {
                future.completeExceptionally(new StorageException("Database operation failed", e));
            } catch (RuntimeException e) {
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    @Override
    public boolean isConnected() {
        return connection != null;
    }

    @Override
    public int schemaVersion() {
        return schemaVersion;
    }

    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                logger.warn("Storage executor did not finish pending work within 5s of shutdown.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                logger.error("Failed to close the database connection", e);
            } finally {
                connection = null;
            }
        }
    }
}
