package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import net.whispersoflore.wolbuild.api.pattern.PatternService;
import net.whispersoflore.wolbuild.api.pattern.SavePatternRequest;
import net.whispersoflore.wolbuild.api.pattern.SavePatternResult;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.wand.WandSettings;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.gui.WandMenu;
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WolBuildCommandTest {

    @Mock
    private WOLBuildBootstrap bootstrap;
    @Mock
    private Player player;
    @Mock
    private Command command;
    @Mock
    private GuiService gui;
    @Mock
    private WandService wand;
    @Mock
    private PatternService patterns;

    private final ServiceRegistry services = new ServiceRegistry();
    private WolBuildCommand wolBuildCommand;

    @BeforeEach
    void setUp() {
        lenient().when(bootstrap.services()).thenReturn(services);
        lenient().when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        wolBuildCommand = new WolBuildCommand(bootstrap, "WOLBuild", "0.1.0-test");
    }

    @Test
    void wandWithNoArgsReportsUnavailableWhenWandServiceIsMissing() {
        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"wand"});

        verify(player).sendMessage("The selection wand is currently unavailable (check WorldEdit/LuckPerms).");
    }

    @Test
    void wandWithNoArgsOpensTheWandMenu() {
        services.register(WandService.class, wand);
        services.register(GuiService.class, gui);

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"wand"});

        verify(gui).openMenu(player, WandMenu.ID);
    }

    @Test
    void wandGiveRequiresPermission() {
        services.register(WandService.class, wand);
        when(player.hasPermission("wolbuild.wand.use")).thenReturn(false);

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"wand", "give"});

        verify(wand, never()).giveWand(any());
    }

    @Test
    void wandGiveDelegatesToWandServiceWhenAuthorized() {
        services.register(WandService.class, wand);
        when(player.hasPermission("wolbuild.wand.use")).thenReturn(true);

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"wand", "give"});

        verify(wand).giveWand(player);
    }

    @Test
    void wandMaterialRequiresManagePermission() {
        services.register(WandService.class, wand);
        when(player.hasPermission("wolbuild.wand.manage")).thenReturn(false);

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"wand", "material", "STICK"});

        verify(wand, never()).updateSettings(any());
    }

    @Test
    void wandMaterialUpdatesSettingsWhenAuthorized() {
        services.register(WandService.class, wand);
        when(player.hasPermission("wolbuild.wand.manage")).thenReturn(true);
        when(wand.settings()).thenReturn(new WandSettings("WOODEN_AXE", true, true));

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"wand", "material", "stick"});

        verify(wand).updateSettings(new WandSettings("STICK", true, true));
    }

    @Test
    void patternsListReportsUnavailableWhenPatternServiceIsMissing() {
        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"patterns", "list"});

        verify(player).sendMessage("The pattern library is currently unavailable.");
    }

    @Test
    void patternsListReportsSavedPatterns() {
        services.register(PatternService.class, patterns);
        PatternRecord record = new PatternRecord(UUID.randomUUID(), "Castle Wall", "Castle",
                List.of(new PatternBlock("stone_bricks", 100)), null, Instant.now());
        when(patterns.list()).thenReturn(List.of(record));

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"patterns", "list"});

        verify(player).sendMessage("Castle Wall [Castle]");
    }

    @Test
    void patternsCreateRequiresManagePermission() {
        services.register(PatternService.class, patterns);
        when(player.hasPermission("wolbuild.patterns.manage")).thenReturn(false);

        wolBuildCommand.onCommand(player, command, "wolbuild",
                new String[]{"patterns", "create", "My Pattern", "General", "stone"});

        verify(patterns, never()).create(any(), any());
    }

    @Test
    void patternsCreateParsesAWeightedPatternInputWhenAuthorized() {
        services.register(PatternService.class, patterns);
        when(player.hasPermission("wolbuild.patterns.manage")).thenReturn(true);
        when(patterns.create(eq(player.getUniqueId()), any())).thenReturn(SavePatternResult.success(
                new PatternRecord(UUID.randomUUID(), "Mix", "General", List.of(), null, Instant.now())));

        wolBuildCommand.onCommand(player, command, "wolbuild",
                new String[]{"patterns", "create", "Mix", "General", "50%stone_bricks,50%cobblestone"});

        org.mockito.ArgumentCaptor<SavePatternRequest> captor = org.mockito.ArgumentCaptor.forClass(SavePatternRequest.class);
        verify(patterns).create(any(), captor.capture());
        assertEquals("Mix", captor.getValue().name());
        assertEquals("General", captor.getValue().category());
        assertEquals(List.of(new PatternBlock("stone_bricks", 50), new PatternBlock("cobblestone", 50)), captor.getValue().blocks());
    }

    @Test
    void patternsCreateTreatsABareBlockIdAsFullWeight() {
        services.register(PatternService.class, patterns);
        when(player.hasPermission("wolbuild.patterns.manage")).thenReturn(true);
        when(patterns.create(any(), any())).thenReturn(SavePatternResult.success(
                new PatternRecord(UUID.randomUUID(), "Solo", "General", List.of(), null, Instant.now())));

        wolBuildCommand.onCommand(player, command, "wolbuild",
                new String[]{"patterns", "create", "Solo", "General", "stone"});

        org.mockito.ArgumentCaptor<SavePatternRequest> captor = org.mockito.ArgumentCaptor.forClass(SavePatternRequest.class);
        verify(patterns).create(any(), captor.capture());
        assertEquals(List.of(new PatternBlock("stone", 100)), captor.getValue().blocks());
    }

    @Test
    void patternsDeleteFindsByNameAndDeletes() {
        services.register(PatternService.class, patterns);
        when(player.hasPermission("wolbuild.patterns.manage")).thenReturn(true);
        PatternRecord record = new PatternRecord(UUID.randomUUID(), "Castle Wall", "Castle", List.of(), null, Instant.now());
        when(patterns.list()).thenReturn(List.of(record));
        when(patterns.delete(record.id())).thenReturn(true);

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"patterns", "delete", "castle wall"});

        verify(patterns).delete(record.id());
    }

    @Test
    void patternsDeleteReportsWhenNoMatchIsFound() {
        services.register(PatternService.class, patterns);
        when(player.hasPermission("wolbuild.patterns.manage")).thenReturn(true);
        when(patterns.list()).thenReturn(List.of());

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"patterns", "delete", "Nonexistent"});

        verify(player).sendMessage("No pattern named 'Nonexistent'.");
    }

    @Test
    void patternsDuplicateFindsByNameAndDuplicates() {
        services.register(PatternService.class, patterns);
        when(player.hasPermission("wolbuild.patterns.manage")).thenReturn(true);
        PatternRecord record = new PatternRecord(UUID.randomUUID(), "Castle Wall", "Castle", List.of(), null, Instant.now());
        when(patterns.list()).thenReturn(List.of(record));
        when(patterns.duplicate(record.id(), "New Wall")).thenReturn(Optional.of(record));

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"patterns", "duplicate", "Castle Wall", "New Wall"});

        verify(patterns).duplicate(record.id(), "New Wall");
    }

    @Test
    void reloadStillWorksAlongsideTheNewSubcommands() {
        when(player.hasPermission("wolbuild.reload")).thenReturn(true);

        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"reload"});

        verify(bootstrap).reloadConfig();
    }

    @Test
    void unknownSubcommandShowsUsageIncludingWandAndPatterns() {
        wolBuildCommand.onCommand(player, command, "wolbuild", new String[]{"nonsense"});

        verify(player).sendMessage("Usage: /wolbuild [reload|debug|wand|patterns]");
    }
}
