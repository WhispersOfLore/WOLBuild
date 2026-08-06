package net.whispersoflore.wolbuild.storage;

import java.time.Instant;
import java.util.UUID;

/**
 * A single authorization decision, sensitive allow/deny per ADR-007
 * ("denials are auditable without leaking data") and docs/PERMISSIONS.md
 * evaluation order step 5. {@code id} is {@code 0} for a record not yet
 * persisted; the repository assigns the real id on insert.
 */
public record AuditRecord(
        long id,
        Instant timestamp,
        UUID actorId,
        String action,
        boolean allowed,
        String reason
) {
    public static AuditRecord of(UUID actorId, String action, boolean allowed, String reason) {
        return new AuditRecord(0, Instant.now(), actorId, action, allowed, reason);
    }
}
