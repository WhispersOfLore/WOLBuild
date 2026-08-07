package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.project.ProjectMembership;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectRole;
import net.whispersoflore.wolbuild.api.project.ProjectStatus;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteProjectRepositoryTest {

    @TempDir
    File tempDir;

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    private SqliteProjectRepository repository() {
        SqliteDatabaseProvider provider = new SqliteDatabaseProvider(new File(tempDir, "projects.db"), logger());
        provider.connect(List.of(SqliteProjectRepository.MIGRATION));
        return new SqliteProjectRepository(provider);
    }

    @Test
    void saveThenFindRoundTripsAllFields() throws ExecutionException, InterruptedException {
        SqliteProjectRepository repository = repository();
        UUID owner = UUID.randomUUID();
        ProjectRecord record = new ProjectRecord(UUID.randomUUID(), "spire district", owner, ProjectStatus.ACTIVE, Instant.now());

        repository.save(record).get();
        Optional<ProjectRecord> found = repository.find(record.id()).get();

        assertTrue(found.isPresent());
        assertEquals("spire district", found.get().name());
        assertEquals(owner, found.get().owner());
        assertEquals(ProjectStatus.ACTIVE, found.get().status());
    }

    @Test
    void findIsEmptyForAnUnknownId() throws ExecutionException, InterruptedException {
        assertTrue(repository().find(UUID.randomUUID()).get().isEmpty());
    }

    @Test
    void addMemberThenRoleOfRoundTrips() throws ExecutionException, InterruptedException {
        SqliteProjectRepository repository = repository();
        UUID projectId = UUID.randomUUID();
        UUID player = UUID.randomUUID();

        repository.addMember(new ProjectMembership(projectId, player, ProjectRole.BUILDER, Instant.now())).get();

        assertEquals(Optional.of(ProjectRole.BUILDER), repository.roleOf(projectId, player).get());
    }

    @Test
    void addMemberTwiceUpdatesTheRoleRatherThanDuplicating() throws ExecutionException, InterruptedException {
        SqliteProjectRepository repository = repository();
        UUID projectId = UUID.randomUUID();
        UUID player = UUID.randomUUID();
        repository.addMember(new ProjectMembership(projectId, player, ProjectRole.VIEWER, Instant.now())).get();

        repository.addMember(new ProjectMembership(projectId, player, ProjectRole.MANAGER, Instant.now())).get();

        assertEquals(Optional.of(ProjectRole.MANAGER), repository.roleOf(projectId, player).get());
    }

    @Test
    void roleOfIsEmptyForANonMember() throws ExecutionException, InterruptedException {
        assertTrue(repository().roleOf(UUID.randomUUID(), UUID.randomUUID()).get().isEmpty());
    }

    @Test
    void removeMemberDeletesTheMembership() throws ExecutionException, InterruptedException {
        SqliteProjectRepository repository = repository();
        UUID projectId = UUID.randomUUID();
        UUID player = UUID.randomUUID();
        repository.addMember(new ProjectMembership(projectId, player, ProjectRole.BUILDER, Instant.now())).get();

        repository.removeMember(projectId, player).get();

        assertTrue(repository.roleOf(projectId, player).get().isEmpty());
    }

    @Test
    void listMembersReturnsEveryMembershipForTheProject() throws ExecutionException, InterruptedException {
        SqliteProjectRepository repository = repository();
        UUID projectId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        UUID builder = UUID.randomUUID();
        repository.addMember(new ProjectMembership(projectId, owner, ProjectRole.OWNER, Instant.now())).get();
        repository.addMember(new ProjectMembership(projectId, builder, ProjectRole.BUILDER, Instant.now())).get();

        List<ProjectMembership> members = repository.listMembers(projectId).get();

        assertEquals(2, members.size());
    }

    @Test
    void listMembersIsEmptyForAProjectWithNoMembers() throws ExecutionException, InterruptedException {
        assertTrue(repository().listMembers(UUID.randomUUID()).get().isEmpty());
    }

    @Test
    void listForMemberReturnsOnlyProjectsThatPlayerBelongsTo() throws ExecutionException, InterruptedException {
        SqliteProjectRepository repository = repository();
        UUID player = UUID.randomUUID();
        UUID otherPlayer = UUID.randomUUID();

        ProjectRecord ownProject = new ProjectRecord(UUID.randomUUID(), "mine", player, ProjectStatus.ACTIVE, Instant.now());
        ProjectRecord otherProject = new ProjectRecord(UUID.randomUUID(), "theirs", otherPlayer, ProjectStatus.ACTIVE, Instant.now());
        repository.save(ownProject).get();
        repository.save(otherProject).get();
        repository.addMember(new ProjectMembership(ownProject.id(), player, ProjectRole.OWNER, Instant.now())).get();
        repository.addMember(new ProjectMembership(otherProject.id(), otherPlayer, ProjectRole.OWNER, Instant.now())).get();

        List<ProjectRecord> projects = repository.listForMember(player).get();

        assertEquals(1, projects.size());
        assertEquals("mine", projects.get(0).name());
    }
}
