package net.whispersoflore.wolbuild.api.authorization;

import java.util.UUID;

/**
 * What is being authorized (ADR-007). {@code permission} is the base
 * permission node being checked; project role, resource ownership,
 * configured limits, and protection-provider context (ADR-007's remaining
 * layers) are added by the phases that implement those concepts (Projects
 * in Phase 8, resource ownership in Phases 6/7, WorldGuard in Phase 9) --
 * this record is not pre-extended with placeholder fields for them.
 */
public record AuthorizationRequest(UUID actorId, String permission) {
}
