package net.whispersoflore.wolbuild.wego;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.wego.DefineMappingRequest;
import net.whispersoflore.wolbuild.api.wego.MappingAuthorityMode;
import net.whispersoflore.wolbuild.api.wego.MappingResult;
import net.whispersoflore.wolbuild.api.wego.WeGoMapping;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.WeGoMappingRepository;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link WeGoMappingService} implementation
 * (docs/features/WeGo-Integration.md). Never imports a WeGo type -- every
 * external identity is an opaque, validated string. Reuses
 * {@code wolbuild.admin} (docs/PERMISSIONS.md: "Administrative
 * configuration and cross-scope management") rather than inventing a new
 * permission node, matching the "extend the documented table first" rule
 * applied in every prior phase. Every {@link AuthorizationService#authorize}
 * call is independently audited (ADR-007/docs/PERMISSIONS.md evaluation
 * order step 5), which is what satisfies this feature's "logs mapping
 * decisions" requirement -- no second, bespoke audit-write path needed.
 */
public final class WeGoMappingManager implements WeGoMappingService {

    private static final String PERMISSION = "wolbuild.admin";

    private final AuthorizationService authorization;
    private final WeGoMappingRepository repository;
    private final WolLogger logger;

    public WeGoMappingManager(AuthorizationService authorization, WeGoMappingRepository repository, WolLogger logger) {
        this.authorization = authorization;
        this.repository = repository;
        this.logger = logger;
    }

    @Override
    public MappingResult define(Player actor, DefineMappingRequest request) {
        AuthorizationDecision decision = authorize(actor);
        if (!decision.allowed()) {
            return MappingResult.failure(decision.reasonCode(), decision.message());
        }

        if (blank(request.externalType()) || blank(request.externalId())) {
            return MappingResult.failure("invalid-external-identity", "External type and id must not be blank.");
        }
        if (blank(request.localType()) || request.localId() == null) {
            return MappingResult.failure("invalid-local-identity", "Local type must not be blank and local id must not be null.");
        }

        Optional<WeGoMapping> existing = repository.findByExternal(request.externalType(), request.externalId()).join();
        if (existing.isPresent()) {
            return MappingResult.failure("mapping-exists",
                    "A mapping already exists for this external identity; remove it before redefining.");
        }

        MappingAuthorityMode mode = request.authorityMode() != null ? request.authorityMode() : MappingAuthorityMode.LOCAL;
        WeGoMapping mapping = new WeGoMapping(UUID.randomUUID(), request.externalType(), request.externalId(),
                request.localType(), request.localId(), mode, Instant.now());

        try {
            repository.save(mapping).join();
        } catch (RuntimeException e) {
            logger.error("Failed to durably save WeGo mapping " + mapping.id(), e);
            return MappingResult.failure("storage-failed", e.getMessage());
        }

        logger.debug("WeGo mapping defined: " + mapping.externalType() + ":" + mapping.externalId()
                + " -> " + mapping.localType() + ":" + mapping.localId() + " (" + mapping.authorityMode() + ")");
        return MappingResult.defined(mapping);
    }

    @Override
    public MappingResult remove(Player actor, UUID mappingId) {
        AuthorizationDecision decision = authorize(actor);
        if (!decision.allowed()) {
            return MappingResult.failure(decision.reasonCode(), decision.message());
        }

        try {
            repository.remove(mappingId).join();
        } catch (RuntimeException e) {
            logger.error("Failed to remove WeGo mapping " + mappingId, e);
            return MappingResult.failure("storage-failed", e.getMessage());
        }

        logger.debug("WeGo mapping removed: " + mappingId);
        return MappingResult.removed();
    }

    @Override
    public Optional<WeGoMapping> resolveByExternal(Player actor, String externalType, String externalId) {
        if (!authorize(actor).allowed()) {
            return Optional.empty();
        }
        return repository.findByExternal(externalType, externalId).join();
    }

    @Override
    public List<WeGoMapping> list(Player actor) {
        if (!authorize(actor).allowed()) {
            return List.of();
        }
        return repository.list().join();
    }

    private AuthorizationDecision authorize(Player actor) {
        return authorization.authorize(new AuthorizationRequest(actor.getUniqueId(), PERMISSION));
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
