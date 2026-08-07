package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.builder.BuilderSession;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.gui.BuilderMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuildCommandTest {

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
    private BuilderService builder;

    private final ServiceRegistry services = new ServiceRegistry();
    private BuildCommand buildCommand;

    @BeforeEach
    void setUp() {
        lenient().when(bootstrap.services()).thenReturn(services);
        lenient().when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        buildCommand = new BuildCommand(bootstrap);
    }

    @Test
    void consoleSenderIsRejected() {
        boolean handled = buildCommand.onCommand(consoleSender, command, "build", new String[0]);

        assertTrue(handled);
        verify(consoleSender).sendMessage("This command can only be used by players.");
    }

    @Test
    void noArgsReportsUnavailableWhenGuiServiceIsMissing() {
        buildCommand.onCommand(player, command, "build", new String[0]);

        verify(player).sendMessage("The builder GUI is currently unavailable.");
    }

    @Test
    void noArgsOpensBuilderMenuWhenGuiServiceIsPresent() {
        services.register(GuiService.class, gui);

        buildCommand.onCommand(player, command, "build", new String[0]);

        verify(gui).openMenu(player, BuilderMenu.ID);
    }

    @Test
    void onSubcommandReportsUnavailableWhenBuilderServiceIsMissing() {
        buildCommand.onCommand(player, command, "build", new String[]{"on"});

        verify(player).sendMessage("Builder Engine is currently unavailable (check WorldEdit/LuckPerms).");
    }

    @Test
    void onSubcommandStartsASessionAndReportsSuccess() {
        services.register(BuilderService.class, builder);
        when(builder.startSession(player)).thenReturn(BuilderResult.success("session-started"));

        buildCommand.onCommand(player, command, "build", new String[]{"on"});

        verify(builder).startSession(player);
        verify(player).sendMessage("OK: session-started");
    }

    @Test
    void onSubcommandReportsFailureFromBuilderService() {
        services.register(BuilderService.class, builder);
        when(builder.startSession(player)).thenReturn(BuilderResult.failure("denied", "no permission"));

        buildCommand.onCommand(player, command, "build", new String[]{"on"});

        verify(player).sendMessage("Failed: denied - no permission");
    }

    @Test
    void offSubcommandEndsTheSessionWithPlayerRequestReason() {
        services.register(BuilderService.class, builder);
        when(builder.endSession(player.getUniqueId(), BuilderSessionEndReason.PLAYER_REQUEST))
                .thenReturn(BuilderResult.success("session-ended"));

        buildCommand.onCommand(player, command, "build", new String[]{"off"});

        verify(builder).endSession(player.getUniqueId(), BuilderSessionEndReason.PLAYER_REQUEST);
    }

    @Test
    void infoSubcommandReportsNoActiveSession() {
        services.register(BuilderService.class, builder);
        when(builder.activeSession(player.getUniqueId())).thenReturn(Optional.empty());

        buildCommand.onCommand(player, command, "build", new String[]{"info"});

        verify(player).sendMessage("No active builder session.");
    }

    @Test
    void infoSubcommandDoesNotMutateAnyState() {
        services.register(BuilderService.class, builder);
        BuilderSession session = new BuilderSession(UUID.randomUUID(), player.getUniqueId(),
                net.whispersoflore.wolbuild.api.builder.BuilderSessionState.ACTIVE, null, 0L, Instant.now(), null, null, null);
        when(builder.activeSession(player.getUniqueId())).thenReturn(Optional.of(session));

        buildCommand.onCommand(player, command, "build", new String[]{"info"});

        verify(builder, never()).startSession(player);
        verify(builder, never()).endSession(player.getUniqueId(), BuilderSessionEndReason.PLAYER_REQUEST);
    }

    @Test
    void unknownSubcommandShowsUsage() {
        services.register(BuilderService.class, builder);

        buildCommand.onCommand(player, command, "build", new String[]{"bogus"});

        verify(player).sendMessage("Usage: /build [on|off|info]");
    }
}
