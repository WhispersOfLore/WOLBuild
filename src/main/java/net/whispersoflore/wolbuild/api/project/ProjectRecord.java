package net.whispersoflore.wolbuild.api.project;

import java.time.Instant;
import java.util.UUID;

/**
 * docs/features/Project-Sessions.md: {@code Project {id, name, owner,
 * roles, scopes, status, createdAt}}. {@code roles} isn't embedded here --
 * membership (who has which role) is a separate, normalized concern, see
 * {@link ProjectMembership} -- and {@code scopes} (world/region boundaries,
 * per ADR-007's problem statement) isn't built this phase: WOLBuild has no
 * world/region-scoping abstraction anywhere yet, and inventing one as a
 * side effect of the Project System would be speculative ahead of the
 * feature that actually needs it (Placement/region policy).
 */
public record ProjectRecord(UUID id, String name, UUID owner, ProjectStatus status, Instant createdAt) {
}
