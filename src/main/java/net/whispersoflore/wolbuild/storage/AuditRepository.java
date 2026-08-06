package net.whispersoflore.wolbuild.storage;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Repository contract for {@link AuditRecord}s (ADR-008). Modules and
 * services depend on this interface, never on {@link SqliteAuditRepository}
 * directly.
 */
public interface AuditRepository {

    CompletableFuture<Void> record(AuditRecord record);

    /** Most recent records first, newest to oldest, capped at {@code limit}. */
    CompletableFuture<List<AuditRecord>> recent(int limit);
}
