package net.whispersoflore.wolbuild.project;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.project.CreateProjectRequest;
import net.whispersoflore.wolbuild.api.project.CreateProjectResult;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectResult;
import net.whispersoflore.wolbuild.api.project.ProjectRole;
import net.whispersoflore.wolbuild.api.project.ProjectStatus;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.ProjectRepository;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectManagerTest {

    @Mock
    private AuthorizationService authorization;
    @Mock
    private ProjectRepository repository;
    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;
    @Mock
    private Player player;

    private final UUID playerId = UUID.randomUUID();
    private ProjectManager manager;

    @BeforeEach
    void setUp() {
        lenient().when(player.getUniqueId()).thenReturn(playerId);
        lenient().when(server.getPluginManager()).thenReturn(pluginManager);
        manager = new ProjectManager(authorization, repository, server, new WolLogger(Logger.getLogger("test"), () -> false));
    }

    private void allow(String permission) {
        lenient().when(authorization.authorize(eq(new AuthorizationRequest(playerId, permission))))
                .thenReturn(AuthorizationDecision.allow("granted"));
    }

    private void deny(String permission) {
        when(authorization.authorize(eq(new AuthorizationRequest(playerId, permission))))
                .thenReturn(AuthorizationDecision.deny("denied", "no permission"));
    }

    // --- permission checks ---

    @Test
    void createFailsWhenPermissionIsDenied() {
        deny("wolbuild.projects.create");

        CreateProjectResult result = manager.create(player, new CreateProjectRequest("spire district"));

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
        verify(repository, never()).save(any());
    }

    @Test
    void addMemberFailsWhenBasePermissionIsDenied() {
        deny("wolbuild.projects.manage");

        ProjectResult result = manager.addMember(player, UUID.randomUUID(), UUID.randomUUID(), ProjectRole.BUILDER);

        assertFalse(result.success());
        assertEquals("denied", result.reasonCode());
    }

    // --- metadata validation ---

    @Test
    void createFailsWithABlankName() {
        allow("wolbuild.projects.create");

        CreateProjectResult result = manager.create(player, new CreateProjectRequest("   "));

        assertFalse(result.success());
        assertEquals("invalid-name", result.reasonCode());
    }

    // --- storage / service lifecycle ---

    @Test
    void createStoresTheProjectAndMakesTheCreatorOwner() {
        allow("wolbuild.projects.create");
        when(repository.save(any())).thenReturn(CompletableFuture.completedFuture(null));
        when(repository.addMember(any())).thenReturn(CompletableFuture.completedFuture(null));

        CreateProjectResult result = manager.create(player, new CreateProjectRequest("spire district"));

        assertTrue(result.success());
        ProjectRecord record = result.record();
        assertEquals("spire district", record.name());
        assertEquals(playerId, record.owner());
        assertEquals(ProjectStatus.ACTIVE, record.status());
        verify(repository).save(record);

        ArgumentCaptor<net.whispersoflore.wolbuild.api.project.ProjectMembership> captor =
                ArgumentCaptor.forClass(net.whispersoflore.wolbuild.api.project.ProjectMembership.class);
        verify(repository).addMember(captor.capture());
        assertEquals(record.id(), captor.getValue().projectId());
        assertEquals(playerId, captor.getValue().playerId());
        assertEquals(ProjectRole.OWNER, captor.getValue().role());
    }

    @Test
    void createFailsWhenStorageThrows() {
        allow("wolbuild.projects.create");
        CompletableFuture<Void> failed = new CompletableFuture<>();
        failed.completeExceptionally(new RuntimeException("disk full"));
        when(repository.save(any())).thenReturn(failed);

        CreateProjectResult result = manager.create(player, new CreateProjectRequest("spire district"));

        assertFalse(result.success());
        assertEquals("storage-failed", result.reasonCode());
    }

    @Test
    void listMembersDelegatesToTheRepository() {
        UUID projectId = UUID.randomUUID();
        List<net.whispersoflore.wolbuild.api.project.ProjectMembership> members =
                List.of(new net.whispersoflore.wolbuild.api.project.ProjectMembership(projectId, playerId, ProjectRole.OWNER, Instant.now()));
        when(repository.listMembers(projectId)).thenReturn(CompletableFuture.completedFuture(members));

        assertEquals(members, manager.listMembers(projectId));
    }

    @Test
    void getDelegatesToTheRepository() {
        UUID id = UUID.randomUUID();
        ProjectRecord record = new ProjectRecord(id, "spire district", playerId, ProjectStatus.ACTIVE, Instant.now());
        when(repository.find(id)).thenReturn(CompletableFuture.completedFuture(Optional.of(record)));

        assertEquals(Optional.of(record), manager.get(id));
    }

    // --- project-role layering (ADR-007: "layers on top of, never replaces") ---

    @Test
    void addMemberFailsWhenActorIsNotAProjectMember() {
        allow("wolbuild.projects.manage");
        UUID projectId = UUID.randomUUID();
        when(repository.roleOf(projectId, playerId)).thenReturn(CompletableFuture.completedFuture(Optional.empty()));

        ProjectResult result = manager.addMember(player, projectId, UUID.randomUUID(), ProjectRole.BUILDER);

        assertFalse(result.success());
        assertEquals("not-a-member", result.reasonCode());
    }

    @Test
    void addMemberFailsWhenActorsProjectRoleCannotManageMembers() {
        allow("wolbuild.projects.manage");
        UUID projectId = UUID.randomUUID();
        when(repository.roleOf(projectId, playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(ProjectRole.BUILDER)));

        ProjectResult result = manager.addMember(player, projectId, UUID.randomUUID(), ProjectRole.VIEWER);

        assertFalse(result.success());
        assertEquals("insufficient-project-role", result.reasonCode());
        verify(repository, never()).addMember(any());
    }

    @Test
    void addMemberSucceedsWhenActorIsOwnerOrManager() {
        allow("wolbuild.projects.manage");
        UUID projectId = UUID.randomUUID();
        UUID target = UUID.randomUUID();
        when(repository.roleOf(projectId, playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(ProjectRole.MANAGER)));
        when(repository.addMember(any())).thenReturn(CompletableFuture.completedFuture(null));

        ProjectResult result = manager.addMember(player, projectId, target, ProjectRole.BUILDER);

        assertTrue(result.success());
        assertEquals("member-added", result.reasonCode());
    }

    @Test
    void removeMemberFailsWhenActorsProjectRoleCannotManageMembers() {
        allow("wolbuild.projects.manage");
        UUID projectId = UUID.randomUUID();
        when(repository.roleOf(projectId, playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(ProjectRole.REVIEWER)));

        ProjectResult result = manager.removeMember(player, projectId, UUID.randomUUID());

        assertFalse(result.success());
        assertEquals("insufficient-project-role", result.reasonCode());
        verify(repository, never()).removeMember(any(), any());
    }

    @Test
    void removeMemberSucceedsWhenActorIsOwner() {
        allow("wolbuild.projects.manage");
        UUID projectId = UUID.randomUUID();
        UUID target = UUID.randomUUID();
        when(repository.roleOf(projectId, playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(ProjectRole.OWNER)));
        when(repository.removeMember(projectId, target)).thenReturn(CompletableFuture.completedFuture(null));

        ProjectResult result = manager.removeMember(player, projectId, target);

        assertTrue(result.success());
        assertEquals("member-removed", result.reasonCode());
    }
}
