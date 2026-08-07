package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetScope;
import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.asset.SaveAssetRequest;
import net.whispersoflore.wolbuild.api.asset.SaveAssetResult;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.catalog.Page;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.AssetRepository;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link AssetService} implementation (ADR-004). Never touches
 * WorldEdit -- an asset's payload, if any, is a referenced schematic id;
 * resolving that payload is {@code SchematicService}'s job, not this
 * class's.
 */
public final class AssetManager implements AssetService {

    private final AuthorizationService authorization;
    private final AssetRepository repository;
    private final WolLogger logger;

    public AssetManager(AuthorizationService authorization, AssetRepository repository, WolLogger logger) {
        this.authorization = authorization;
        this.repository = repository;
        this.logger = logger;
    }

    @Override
    public SaveAssetResult save(Player player, SaveAssetRequest request) {
        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(player.getUniqueId(), "wolbuild.assets.manage"));
        if (!decision.allowed()) {
            return SaveAssetResult.failure(decision.reasonCode(), decision.message());
        }

        if (request.name() == null || request.name().isBlank()) {
            return SaveAssetResult.failure("invalid-name", "Asset name must not be blank.");
        }
        if (request.type() == null || request.type().isBlank()) {
            return SaveAssetResult.failure("invalid-type", "Asset type must not be blank.");
        }
        if (request.scope() == AssetScope.PROJECT && request.projectId() == null) {
            return SaveAssetResult.failure("missing-project", "A project id is required for PROJECT-scoped assets.");
        }

        AssetRecord record = new AssetRecord(
                UUID.randomUUID(), request.name(), request.type(), player.getUniqueId(), request.scope(), request.projectId(),
                request.tags() != null ? List.copyOf(request.tags()) : List.of(),
                request.linkedSchematicId(), 1, Instant.now());

        try {
            repository.save(record).join();
        } catch (RuntimeException e) {
            logger.error("Failed to durably save asset " + record.id(), e);
            return SaveAssetResult.failure("storage-failed", e.getMessage());
        }

        logger.debug("Asset saved: " + record.id() + " (" + record.name() + ")");
        return SaveAssetResult.success(record);
    }

    @Override
    public Optional<AssetRecord> get(UUID assetId) {
        return repository.find(assetId).join();
    }

    @Override
    public Page<AssetRecord> search(AssetQuery query, int page, int pageSize) {
        return repository.search(query, page, pageSize).join();
    }
}
