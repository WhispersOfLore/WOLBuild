package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.project.ProjectMembership;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface ProjectRepository {

    CompletableFuture<Void> save(ProjectRecord record);

    CompletableFuture<Optional<ProjectRecord>> find(UUID id);

    CompletableFuture<List<ProjectRecord>> listForMember(UUID playerId);

    /** Every membership row for {@code projectId}, for the Project GUI's membership display. */
    CompletableFuture<List<ProjectMembership>> listMembers(UUID projectId);

    CompletableFuture<Optional<ProjectRole>> roleOf(UUID projectId, UUID playerId);

    /** Inserts or, if the member already exists, updates their role. */
    CompletableFuture<Void> addMember(ProjectMembership membership);

    CompletableFuture<Void> removeMember(UUID projectId, UUID playerId);
}
