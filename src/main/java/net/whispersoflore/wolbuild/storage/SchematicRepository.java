package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Repository contract for {@link SchematicRecord} metadata and its
 * separately-stored payload (ADR-008, docs/ARCHITECTURE_REVIEW.md "Storage
 * recommendation": payloads never live inline in the metadata database).
 * Modules depend on this interface, never on {@code SqliteSchematicRepository}
 * directly.
 */
public interface SchematicRepository {

    CompletableFuture<Void> save(SchematicRecord record, byte[] payload);

    CompletableFuture<Optional<SchematicRecord>> find(UUID id);

    CompletableFuture<Optional<byte[]>> loadPayload(UUID id);

    /** Newest first. */
    CompletableFuture<List<SchematicRecord>> listByOwner(UUID owner);
}
