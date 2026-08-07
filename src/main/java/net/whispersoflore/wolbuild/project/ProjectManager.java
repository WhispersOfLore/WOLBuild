package net.whispersoflore.wolbuild.project;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.events.ProjectMemberAddedEvent;
import net.whispersoflore.wolbuild.api.events.ProjectStateChangedEvent;
import net.whispersoflore.wolbuild.api.project.CreateProjectRequest;
import net.whispersoflore.wolbuild.api.project.CreateProjectResult;
import net.whispersoflore.wolbuild.api.project.ProjectMembership;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectResult;
import net.whispersoflore.wolbuild.api.project.ProjectRole;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.api.project.ProjectStatus;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.ProjectRepository;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link ProjectService} implementation (ADR-007, docs/features/Project-Sessions.md).
 * Membership mutations check the base {@code wolbuild.projects.manage}
 * permission first, then the actor's project role separately -- see this
 * interface's own javadoc for why that's two checks, not a retrofit of the
 * shared {@code AuthorizationRequest} contract.
 */
public final class ProjectManager implements ProjectService {

    private final AuthorizationService authorization;
    private final ProjectRepository repository;
    private final Server server;
    private final WolLogger logger;

    public ProjectManager(AuthorizationService authorization, ProjectRepository repository, Server server, WolLogger logger) {
        this.authorization = authorization;
        this.repository = repository;
        this.server = server;
        this.logger = logger;
    }

    @Override
    public CreateProjectResult create(Player player, CreateProjectRequest request) {
        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(player.getUniqueId(), "wolbuild.projects.create"));
        if (!decision.allowed()) {
            return CreateProjectResult.failure(decision.reasonCode(), decision.message());
        }

        if (request.name() == null || request.name().isBlank()) {
            return CreateProjectResult.failure("invalid-name", "Project name must not be blank.");
        }

        ProjectRecord record = new ProjectRecord(UUID.randomUUID(), request.name(), player.getUniqueId(),
                ProjectStatus.ACTIVE, Instant.now());

        try {
            repository.save(record).join();
            repository.addMember(new ProjectMembership(record.id(), player.getUniqueId(), ProjectRole.OWNER, Instant.now())).join();
        } catch (RuntimeException e) {
            logger.error("Failed to durably create project " + record.id(), e);
            return CreateProjectResult.failure("storage-failed", e.getMessage());
        }

        server.getPluginManager().callEvent(new ProjectStateChangedEvent(player, record));
        server.getPluginManager().callEvent(new ProjectMemberAddedEvent(player, record.id(), player.getUniqueId(), ProjectRole.OWNER));
        logger.debug("Project created: " + record.id() + " (" + record.name() + ")");
        return CreateProjectResult.success(record);
    }

    @Override
    public Optional<ProjectRecord> get(UUID projectId) {
        return repository.find(projectId).join();
    }

    @Override
    public List<ProjectRecord> listForMember(UUID playerId) {
        return repository.listForMember(playerId).join();
    }

    @Override
    public List<ProjectMembership> listMembers(UUID projectId) {
        return repository.listMembers(projectId).join();
    }

    @Override
    public Optional<ProjectRole> roleOf(UUID projectId, UUID playerId) {
        return repository.roleOf(projectId, playerId).join();
    }

    @Override
    public ProjectResult addMember(Player actor, UUID projectId, UUID targetPlayerId, ProjectRole role) {
        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(actor.getUniqueId(), "wolbuild.projects.manage"));
        if (!decision.allowed()) {
            return ProjectResult.failure(decision.reasonCode(), decision.message());
        }

        Optional<ProjectResult> roleCheck = requireCanManage(projectId, actor.getUniqueId());
        if (roleCheck.isPresent()) {
            return roleCheck.get();
        }

        try {
            repository.addMember(new ProjectMembership(projectId, targetPlayerId, role, Instant.now())).join();
        } catch (RuntimeException e) {
            return ProjectResult.failure("storage-failed", e.getMessage());
        }

        server.getPluginManager().callEvent(new ProjectMemberAddedEvent(actor, projectId, targetPlayerId, role));
        return ProjectResult.success("member-added");
    }

    @Override
    public ProjectResult removeMember(Player actor, UUID projectId, UUID targetPlayerId) {
        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(actor.getUniqueId(), "wolbuild.projects.manage"));
        if (!decision.allowed()) {
            return ProjectResult.failure(decision.reasonCode(), decision.message());
        }

        Optional<ProjectResult> roleCheck = requireCanManage(projectId, actor.getUniqueId());
        if (roleCheck.isPresent()) {
            return roleCheck.get();
        }

        try {
            repository.removeMember(projectId, targetPlayerId).join();
        } catch (RuntimeException e) {
            return ProjectResult.failure("storage-failed", e.getMessage());
        }

        return ProjectResult.success("member-removed");
    }

    /** Empty when the actor may manage this project's membership; otherwise the failure to return. */
    private Optional<ProjectResult> requireCanManage(UUID projectId, UUID actorId) {
        Optional<ProjectRole> actorRole = repository.roleOf(projectId, actorId).join();
        if (actorRole.isEmpty()) {
            return Optional.of(ProjectResult.failure("not-a-member", "You are not a member of this project."));
        }
        if (!actorRole.get().canManageMembers()) {
            return Optional.of(ProjectResult.failure("insufficient-project-role",
                    "Only the project's Owner or Manager can change membership."));
        }
        return Optional.empty();
    }
}
