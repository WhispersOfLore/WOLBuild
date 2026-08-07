package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.catalog.Page;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Repository contract for {@link AssetRecord} metadata (ADR-008, ADR-004).
 * Metadata only -- an asset's payload, if any, is a referenced
 * {@code SchematicRecord}, never duplicated here.
 */
public interface AssetRepository {

    CompletableFuture<Void> save(AssetRecord record);

    CompletableFuture<Optional<AssetRecord>> find(UUID id);

    CompletableFuture<Page<AssetRecord>> search(AssetQuery query, int page, int pageSize);
}
