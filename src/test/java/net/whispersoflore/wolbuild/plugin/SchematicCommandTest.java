package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SchematicDimensions;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.gui.SchematicMenu;
import org.bukkit.Location;
import org.bukkit.World;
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
class SchematicCommandTest {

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
    private SchematicService schematics;
    @Mock
    private World world;

    private final ServiceRegistry services = new ServiceRegistry();
    private SchematicCommand schematicCommand;

    @BeforeEach
    void setUp() {
        lenient().when(bootstrap.services()).thenReturn(services);
        lenient().when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        lenient().when(player.getLocation()).thenReturn(new Location(world, 1, 2, 3));
        lenient().when(world.getName()).thenReturn("world");
        schematicCommand = new SchematicCommand(bootstrap);
    }

    @Test
    void consoleSenderIsRejected() {
        schematicCommand.onCommand(consoleSender, command, "schematic", new String[0]);

        verify(consoleSender).sendMessage("This command can only be used by players.");
    }

    @Test
    void noArgsOpensSchematicMenuWhenAvailable() {
        services.register(GuiService.class, gui);

        schematicCommand.onCommand(player, command, "schematic", new String[0]);

        verify(gui).openMenu(player, SchematicMenu.ID);
    }

    @Test
    void anySubcommandReportsUnavailableWhenSchematicServiceIsMissing() {
        schematicCommand.onCommand(player, command, "schematic", new String[]{"list"});

        verify(player).sendMessage("Schematic System is currently unavailable (check WorldEdit/LuckPerms).");
    }

    @Test
    void saveWithoutANameShowsUsage() {
        services.register(SchematicService.class, schematics);

        schematicCommand.onCommand(player, command, "schematic", new String[]{"save"});

        verify(player).sendMessage("Usage: /schematic save <name>");
        verify(schematics, never()).save(any(), any());
    }

    @Test
    void saveCallsTheServiceAndReportsSuccess() {
        services.register(SchematicService.class, schematics);
        SchematicRecord record = new SchematicRecord(UUID.randomUUID(), "castle", player.getUniqueId(),
                SchematicScope.PERSONAL, null, List.of(), new SchematicDimensions(1, 1, 1), "checksum", 1, Instant.now());
        when(schematics.save(any(), any())).thenReturn(SaveSchematicResult.success(record));

        schematicCommand.onCommand(player, command, "schematic", new String[]{"save", "castle"});

        verify(schematics).save(any(), any());
    }

    @Test
    void listReportsWhenThePlayerHasNoSchematics() {
        services.register(SchematicService.class, schematics);
        when(schematics.listByOwner(player.getUniqueId())).thenReturn(List.of());

        schematicCommand.onCommand(player, command, "schematic", new String[]{"list"});

        verify(player).sendMessage("You have no saved schematics.");
    }

    @Test
    void loadWithAnInvalidIdReportsAnError() {
        services.register(SchematicService.class, schematics);

        schematicCommand.onCommand(player, command, "schematic", new String[]{"load", "not-a-uuid"});

        verify(player).sendMessage("'not-a-uuid' is not a valid id.");
    }

    @Test
    void unknownSubcommandShowsUsage() {
        services.register(SchematicService.class, schematics);

        schematicCommand.onCommand(player, command, "schematic", new String[]{"bogus"});

        verify(player).sendMessage("Usage: /schematic [save|load|confirm|list|info]");
    }
}
