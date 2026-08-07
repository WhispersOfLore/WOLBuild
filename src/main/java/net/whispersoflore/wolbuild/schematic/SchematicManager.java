package net.whispersoflore.wolbuild.schematic;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.events.SchematicPlacementCommittedEvent;
import net.whispersoflore.wolbuild.api.events.SchematicPlacementPlanEvent;
import net.whispersoflore.wolbuild.api.events.SchematicSavedEvent;
import net.whispersoflore.wolbuild.api.schematic.CommitPlacementResult;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SchematicDimensions;
import net.whispersoflore.wolbuild.api.schematic.SchematicPlacement;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.api.worldedit.OperationResult;
import net.whispersoflore.wolbuild.api.worldedit.PasteOptions;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.SchematicRepository;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link SchematicService} implementation (ADR-005). Composes
 * {@link WorldEditService} (capture/load, never called for a real paste
 * until {@link #confirm}), {@link AuthorizationService}, {@link SchematicRepository},
 * and {@link PendingPlacementTracker}. Never imports a WorldEdit or JDBC
 * type directly -- only the WOLBuild service/repository contracts.
 */
public final class SchematicManager implements SchematicService {

    private final WorldEditService worldEdit;
    private final AuthorizationService authorization;
    private final SchematicRepository repository;
    private final PendingPlacementTracker placements;
    private final Server server;
    private final WolLogger logger;

    public SchematicManager(WorldEditService worldEdit, AuthorizationService authorization,
                             SchematicRepository repository, PendingPlacementTracker placements,
                             Server server, WolLogger logger) {
        this.worldEdit = worldEdit;
        this.authorization = authorization;
        this.repository = repository;
        this.placements = placements;
        this.server = server;
        this.logger = logger;
    }

    @Override
    public SaveSchematicResult save(Player player, SaveSchematicRequest request) {
        AuthorizationDecision decision = authorize(player, "wolbuild.schematics.save");
        if (!decision.allowed()) {
            return SaveSchematicResult.failure(decision.reasonCode(), decision.message());
        }

        if (request.name() == null || request.name().isBlank()) {
            return SaveSchematicResult.failure("invalid-name", "Schematic name must not be blank.");
        }
        if (request.scope() == SchematicScope.PROJECT && request.projectId() == null) {
            return SaveSchematicResult.failure("missing-project", "A project id is required for PROJECT-scoped schematics.");
        }

        Optional<RegionBounds> selection = worldEdit.currentSelection(player);
        if (selection.isEmpty()) {
            return SaveSchematicResult.failure("no-selection", "No WorldEdit selection is defined.");
        }

        Optional<byte[]> payload = worldEdit.captureSelectionAsSchematic(player);
        if (payload.isEmpty()) {
            return SaveSchematicResult.failure("capture-failed", "Failed to capture the selection.");
        }

        RegionBounds bounds = selection.get();
        SchematicDimensions dimensions = new SchematicDimensions(bounds.width(), bounds.height(), bounds.length());
        SchematicRecord record = new SchematicRecord(
                UUID.randomUUID(), request.name(), player.getUniqueId(), request.scope(), request.projectId(),
                request.tags() != null ? List.copyOf(request.tags()) : List.of(),
                dimensions, checksum(payload.get()), 1, Instant.now());

        try {
            repository.save(record, payload.get()).join();
        } catch (RuntimeException e) {
            logger.error("Failed to durably save schematic " + record.id(), e);
            return SaveSchematicResult.failure("storage-failed", e.getMessage());
        }

        server.getPluginManager().callEvent(new SchematicSavedEvent(player, record));
        logger.debug("Schematic saved: " + record.id() + " (" + record.name() + ")");
        return SaveSchematicResult.success(record);
    }

    @Override
    public Optional<SchematicRecord> get(UUID schematicId) {
        return repository.find(schematicId).join();
    }

    @Override
    public List<SchematicRecord> listByOwner(UUID ownerId) {
        return repository.listByOwner(ownerId).join();
    }

    @Override
    public LoadSchematicResult load(Player player, LoadSchematicRequest request) {
        AuthorizationDecision decision = authorize(player, "wolbuild.schematics.load");
        if (!decision.allowed()) {
            return LoadSchematicResult.failure(decision.reasonCode(), decision.message());
        }

        if (request.target() == null) {
            return LoadSchematicResult.failure("missing-target", "A placement target position is required.");
        }

        Optional<SchematicRecord> recordOpt;
        try {
            recordOpt = repository.find(request.schematicId()).join();
        } catch (RuntimeException e) {
            return LoadSchematicResult.failure("storage-failed", e.getMessage());
        }
        if (recordOpt.isEmpty()) {
            return LoadSchematicResult.failure("not-found", "Schematic not found.");
        }
        SchematicRecord record = recordOpt.get();

        Optional<byte[]> payload;
        try {
            payload = repository.loadPayload(request.schematicId()).join();
        } catch (RuntimeException e) {
            return LoadSchematicResult.failure("storage-failed", e.getMessage());
        }
        if (payload.isEmpty()) {
            return LoadSchematicResult.failure("payload-missing", "Schematic payload is missing.");
        }

        OperationResult loaded = worldEdit.loadSchematicIntoClipboard(player, payload.get());
        if (!loaded.success()) {
            return LoadSchematicResult.failure("load-failed", loaded.errorMessage());
        }

        SchematicPlacement placement = new SchematicPlacement(
                UUID.randomUUID(), record.id(), player.getUniqueId(), request.target(), record.dimensions(), Instant.now());

        SchematicPlacementPlanEvent planEvent = new SchematicPlacementPlanEvent(player, placement);
        server.getPluginManager().callEvent(planEvent);
        if (planEvent.isCancelled()) {
            return LoadSchematicResult.failure("plan-cancelled", "Placement plan was cancelled.");
        }

        placements.put(placement);
        return LoadSchematicResult.success(placement);
    }

    @Override
    public CommitPlacementResult confirm(Player player, UUID placementId) {
        AuthorizationDecision decision = authorize(player, "wolbuild.preview.confirm");
        if (!decision.allowed()) {
            return CommitPlacementResult.failure(decision.reasonCode(), decision.message());
        }

        Optional<SchematicPlacement> placementOpt = placements.get(placementId);
        if (placementOpt.isEmpty()) {
            return CommitPlacementResult.failure("no-such-placement", "No pending placement with that id.");
        }
        SchematicPlacement placement = placementOpt.get();
        if (!placement.actorId().equals(player.getUniqueId())) {
            return CommitPlacementResult.failure("not-owner", "This placement belongs to another player.");
        }

        OperationResult result = worldEdit.paste(player, PasteOptions.at(placement.target()));
        placements.remove(placementId);
        if (!result.success()) {
            return CommitPlacementResult.failure("commit-failed", result.errorMessage());
        }

        server.getPluginManager().callEvent(new SchematicPlacementCommittedEvent(player, placement, result.affectedBlocks()));
        logger.debug("Schematic placement committed: " + placement.placementId() + " (" + result.affectedBlocks() + " blocks)");
        return CommitPlacementResult.success(result.affectedBlocks());
    }

    @Override
    public void cancel(UUID placementId) {
        placements.remove(placementId);
    }

    private AuthorizationDecision authorize(Player player, String permission) {
        return authorization.authorize(new AuthorizationRequest(player.getUniqueId(), permission));
    }

    private static String checksum(byte[] payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(payload));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
