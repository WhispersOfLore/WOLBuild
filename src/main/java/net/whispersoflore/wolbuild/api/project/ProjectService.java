package net.whispersoflore.wolbuild.api.project;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * WOLBuild's sole entry point onto project/team context (ADR-007, docs/features/Project-Sessions.md).
 * A project role only ever adds scoped capability on top of an already-granted
 * base permission -- it never substitutes for one. That's why every
 * membership mutation here checks the base {@code wolbuild.projects.manage}
 * permission first, then separately checks the actor's project role
 * ({@link ProjectRole#canManageMembers()}) -- two distinct layers, not one
 * generic request, matching ADR-007's "layers on top of, never replaces"
 * framing without retrofitting the shared {@code AuthorizationRequest}
 * contract other modules already depend on.
 * <p>
 * {@code ProjectSession} (temporal "actively working in project X" tracking,
 * per docs/features/Project-Sessions.md) and world/region scope policy are
 * not part of this foundation -- see the Phase 8 completion notes for why.
 */
public interface ProjectService {

    CreateProjectResult create(Player player, CreateProjectRequest request);

    Optional<ProjectRecord> get(UUID projectId);

    /** Every project {@code playerId} is a member of. */
    List<ProjectRecord> listForMember(UUID playerId);

    /** Every membership row for {@code projectId} (player-experience layer: Project GUI membership display). */
    List<ProjectMembership> listMembers(UUID projectId);

    Optional<ProjectRole> roleOf(UUID projectId, UUID playerId);

    /** {@code actor} must hold {@code wolbuild.projects.manage} and an OWNER/MANAGER role on this project. */
    ProjectResult addMember(Player actor, UUID projectId, UUID targetPlayerId, ProjectRole role);

    ProjectResult removeMember(Player actor, UUID projectId, UUID targetPlayerId);
}
