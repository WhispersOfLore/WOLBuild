package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.wego.MappingResult;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.gui.WeGoMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeGoCommandTest {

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
    private WeGoMappingService mappings;

    private final ServiceRegistry services = new ServiceRegistry();
    private WeGoCommand weGoCommand;

    @BeforeEach
    void setUp() {
        lenient().when(bootstrap.services()).thenReturn(services);
        lenient().when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        weGoCommand = new WeGoCommand(bootstrap);
    }

    @Test
    void consoleSenderIsRejected() {
        weGoCommand.onCommand(consoleSender, command, "wego", new String[0]);

        verify(consoleSender).sendMessage("This command can only be used by players.");
    }

    @Test
    void anyInvocationReportsUnavailableWhenMappingServiceIsMissing() {
        weGoCommand.onCommand(player, command, "wego", new String[0]);

        verify(player).sendMessage("WeGo mapping management is currently unavailable (check LuckPerms).");
    }

    @Test
    void noArgsOpensWeGoMenuWhenBothServicesAreAvailable() {
        services.register(WeGoMappingService.class, mappings);
        services.register(GuiService.class, gui);

        weGoCommand.onCommand(player, command, "wego", new String[0]);

        verify(gui).openMenu(player, WeGoMenu.ID);
    }

    @Test
    void listDelegatesToTheMappingService() {
        services.register(WeGoMappingService.class, mappings);
        when(mappings.list(player)).thenReturn(List.of());

        weGoCommand.onCommand(player, command, "wego", new String[]{"list"});

        verify(mappings).list(player);
    }

    @Test
    void defineWithTooFewArgsShowsUsage() {
        services.register(WeGoMappingService.class, mappings);

        weGoCommand.onCommand(player, command, "wego", new String[]{"define", "role", "ext-1"});

        verify(player).sendMessage("Usage: /wego define <externalType> <externalId> <localType> <localId> [authorityMode]");
    }

    @Test
    void defineWithAnInvalidLocalIdReportsAnError() {
        services.register(WeGoMappingService.class, mappings);

        weGoCommand.onCommand(player, command, "wego", new String[]{"define", "role", "ext-1", "project", "not-a-uuid"});

        verify(player).sendMessage("'not-a-uuid' is not a valid local id.");
    }

    @Test
    void removeWithAnInvalidIdReportsAnError() {
        services.register(WeGoMappingService.class, mappings);

        weGoCommand.onCommand(player, command, "wego", new String[]{"remove", "not-a-uuid"});

        verify(player).sendMessage("'not-a-uuid' is not a valid id.");
    }

    @Test
    void removeDelegatesToTheMappingService() {
        services.register(WeGoMappingService.class, mappings);
        UUID mappingId = UUID.randomUUID();
        when(mappings.remove(player, mappingId)).thenReturn(MappingResult.removed());

        weGoCommand.onCommand(player, command, "wego", new String[]{"remove", mappingId.toString()});

        verify(mappings).remove(player, mappingId);
        verify(player).sendMessage("Mapping removed.");
    }
}
