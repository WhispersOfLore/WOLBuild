package net.whispersoflore.wolbuild.authorization;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.authorization.PermissionResolver;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.AuditRecord;
import net.whispersoflore.wolbuild.storage.AuditRepository;

import java.util.Optional;

/**
 * {@link AuthorizationService} implementing ADR-007's evaluation order:
 * base permission, then project role, resource ownership/policy, configured
 * limits, and protection-provider input. Only the base-permission layer
 * (LuckPerms-backed, via {@link PermissionResolver}) has a real
 * implementation yet -- project role arrives in Phase 8, resource
 * ownership/limits in Phases 6/7, WorldGuard in Phase 9. Per ADR-007 those
 * layers can only ever narrow an allow, never grant one the base layer
 * denied, so evaluating just this layer today is correct, not incomplete
 * in a way that could over-grant access.
 * <p>
 * Every decision is recorded to the {@link AuditRepository}
 * (docs/PERMISSIONS.md evaluation order step 5), matching or denying
 * without disclosing hidden resources.
 */
public final class LayeredAuthorizationService implements AuthorizationService {

    private final PermissionResolver permissions;
    private final AuditRepository audit;
    private final WolLogger logger;

    public LayeredAuthorizationService(PermissionResolver permissions, AuditRepository audit, WolLogger logger) {
        this.permissions = permissions;
        this.audit = audit;
        this.logger = logger;
    }

    @Override
    public AuthorizationDecision authorize(AuthorizationRequest request) {
        AuthorizationDecision decision = evaluateBasePermission(request);
        recordDecision(request, decision);
        return decision;
    }

    private AuthorizationDecision evaluateBasePermission(AuthorizationRequest request) {
        Optional<Boolean> result = permissions.checkPermission(request.actorId(), request.permission());
        if (result.isEmpty()) {
            return AuthorizationDecision.deny("base-permission-unresolved",
                    "Could not resolve '" + request.permission() + "' through LuckPerms; failing closed.");
        }
        if (!result.get()) {
            return AuthorizationDecision.deny("base-permission-denied",
                    "Missing permission '" + request.permission() + "'.");
        }
        return AuthorizationDecision.allow("base-permission-granted");
    }

    private void recordDecision(AuthorizationRequest request, AuthorizationDecision decision) {
        AuditRecord record = AuditRecord.of(
                request.actorId(), request.permission(), decision.allowed(), decision.reasonCode());
        audit.record(record).exceptionally(e -> {
            logger.error("Failed to persist audit record for '" + request.permission() + "'", e);
            return null;
        });
    }
}
