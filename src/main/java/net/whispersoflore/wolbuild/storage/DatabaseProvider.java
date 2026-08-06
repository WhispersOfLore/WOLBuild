package net.whispersoflore.wolbuild.storage;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Repository boundary contract (ADR-008: "modules depend on repository
 * contracts; storage providers own persistence, migrations, transactions,
 * and payload handling"). SQLite is the only implementation in Phase 2
 * (docs/ARCHITECTURE_REVIEW.md "Storage recommendation"); a future
 * MySQL/PostgreSQL provider implements the same contract without any
 * repository code changing.
 */
public interface DatabaseProvider {

    /** Opens the connection and applies any pending migrations, in ascending version order. */
    void connect(List<Migration> migrations) throws StorageException;

    /** Runs {@code work} against the storage connection off the calling thread. */
    <T> CompletableFuture<T> execute(SqlWork<T> work);

    boolean isConnected();

    /** Highest applied migration version, or 0 before {@link #connect} completes. */
    int schemaVersion();

    /** Waits for queued work to finish, then releases the connection. Must not throw. */
    void close();
}
