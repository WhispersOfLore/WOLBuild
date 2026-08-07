package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.project.CreateProjectRequest;
import net.whispersoflore.wolbuild.api.project.CreateProjectResult;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.api.project.ProjectStatus;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.gui.ProjectMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectCommandTest {

    @Mock
    private WOLBuildBootstrap bootstrap;
    @Mock
    private CommandSender consoleSender;
    @Mock
    private Player player;
    @Mock
    private Command command;
    @Mock
    private GuiService gui;
    @Mock
    private ProjectService projects;

    private final ServiceRegistry services = new ServiceRegistry();
    private ProjectCommand projectCommand;

    @BeforeEach
    void setUp() {
        lenient().when(bootstrap.services()).thenReturn(services);
        lenient().when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        projectCommand = new ProjectCommand(bootstrap);
    }

    @Test
    void consoleSenderIsRejected() {
        projectCommand.onCommand(consoleSender, command, "project", new String[0]);

        verify(consoleSender).sendMessage("This command can only be used by players.");
    }

    @Test
    void noArgsOpensProjectMenuWhenAvailable() {
        services.register(GuiService.class, gui);

        projectCommand.onCommand(player, command, "project", new String[0]);

        verify(gui).openMenu(player, ProjectMenu.ID);
    }

    @Test
    void anySubcommandReportsUnavailableWhenProjectServiceIsMissing() {
        projectCommand.onCommand(player, command, "project", new String[]{"list"});

        verify(player).sendMessage("Project System is currently unavailable (check LuckPerms).");
    }

    @Test
    void createWithoutANameShowsUsage() {
        services.register(ProjectService.class, projects);

        projectCommand.onCommand(player, command, "project", new String[]{"create"});

        verify(player).sendMessage("Usage: /project create <name>");
        verify(projects, never()).create(any(), any());
    }

    @Test
    void createJoinsMultiWordNamesAndCallsTheService() {
        services.register(ProjectService.class, projects);
        ProjectRecord record = new ProjectRecord(UUID.randomUUID(), "spire district", player.getUniqueId(),
                ProjectStatus.ACTIVE, Instant.now());
        when(projects.create(any(), any())).thenReturn(CreateProjectResult.success(record));

        projectCommand.onCommand(player, command, "project", new String[]{"create", "spire", "district"});

        verify(projects).create(player, new CreateProjectRequest("spire district"));
    }

    @Test
    void listDelegatesToListForMember() {
        services.register(ProjectService.class, projects);
        when(projects.listForMember(player.getUniqueId())).thenReturn(List.of());

        projectCommand.onCommand(player, command, "project", new String[]{"list"});

        verify(player).sendMessage("You are not a member of any project.");
    }

    @Test
    void membersWithAnInvalidIdReportsAnError() {
        services.register(ProjectService.class, projects);

        projectCommand.onCommand(player, command, "project", new String[]{"members", "not-a-uuid"});

        verify(player).sendMessage("'not-a-uuid' is not a valid id.");
    }

    @Test
    void addMemberWithTooFewArgsShowsUsage() {
        services.register(ProjectService.class, projects);

        projectCommand.onCommand(player, command, "project", new String[]{"addmember", UUID.randomUUID().toString()});

        verify(player).sendMessage("Usage: /project addmember <projectId> <player> <role>");
    }
}
