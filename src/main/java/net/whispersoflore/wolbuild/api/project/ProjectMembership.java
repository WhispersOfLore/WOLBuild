package net.whispersoflore.wolbuild.api.project;

import java.time.Instant;
import java.util.UUID;

public record ProjectMembership(UUID projectId, UUID playerId, ProjectRole role, Instant joinedAt) {
}
