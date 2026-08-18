package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import net.whispersoflore.wolbuild.api.pattern.PatternService;
import net.whispersoflore.wolbuild.api.pattern.SavePatternRequest;
import net.whispersoflore.wolbuild.api.pattern.SavePatternResult;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.wand.WandSettings;
import net.whispersoflore.wolbuild.gui.WandMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * {@code /wolbuild} command fallback (docs/COMMANDS.md). GUI opening
 * (README.md "Open the primary WOLBuild interface") arrives with the GUI
 * framework in Phase 5; until then the bare command reports basic status.
 * {@code reload} and {@code debug} match the permission nodes declared in
 * docs/PERMISSIONS.md ({@code wolbuild.reload}, {@code wolbuild.admin}).
 * <p>
 * {@code wand} and {@code patterns} (docs/features/WorldEdit-Tools.md) are
 * the power-user command surface next to the GUI -- free-text pattern
 * name/composition can only be entered this way, since no WOLBuild menu has
 * chat/anvil text capture yet (same limitation {@code SchematicCommand}'s
 * {@code save <name>} already documents for schematic naming).
 */
public final class WolBuildCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload", "debug", "wand", "patterns");
    private static final List<String> WAND_SUBCOMMANDS = List.of("give", "material");
    private static final List<String> PATTERN_SUBCOMMANDS = List.of("list", "create", "delete", "duplicate");

    private final WOLBuildBootstrap bootstrap;
    private final String pluginName;
    private final String pluginVersion;

    public WolBuildCommand(WOLBuildBootstrap bootstrap, String pluginName, String pluginVersion) {
        this.bootstrap = bootstrap;
        this.pluginName = pluginName;
        this.pluginVersion = pluginVersion;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(pluginName + " " + pluginVersion + " is running.");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                if (!sender.hasPermission("wolbuild.reload")) {
                    sender.sendMessage("You do not have permission to reload WOLBuild.");
                    return true;
                }
                try {
                    bootstrap.reloadConfig();
                    sender.sendMessage("WOLBuild configuration reloaded.");
                } catch (RuntimeException e) {
                    sender.sendMessage("Reload failed: " + e.getMessage());
                }
                return true;
            }
            case "debug" -> {
                if (!sender.hasPermission("wolbuild.admin")) {
                    sender.sendMessage("You do not have permission to view WOLBuild diagnostics.");
                    return true;
                }
                bootstrap.debugReport().forEach(sender::sendMessage);
                return true;
            }
            case "wand" -> {
                return handleWand(sender, label, args);
            }
            case "patterns" -> {
                return handlePatterns(sender, label, args);
            }
            default -> {
                sender.sendMessage("Usage: /" + label + " [reload|debug|wand|patterns]");
                return true;
            }
        }
    }

    private boolean handleWand(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }
        Optional<WandService> wandOpt = bootstrap.services().get(WandService.class);
        if (wandOpt.isEmpty()) {
            sender.sendMessage("The selection wand is currently unavailable (check WorldEdit/LuckPerms).");
            return true;
        }
        WandService wand = wandOpt.get();

        if (args.length == 1) {
            Optional<GuiService> gui = bootstrap.services().get(GuiService.class);
            if (gui.isEmpty()) {
                sender.sendMessage("The wand GUI is currently unavailable.");
                return true;
            }
            gui.get().openMenu(player, WandMenu.ID);
            return true;
        }

        switch (args[1].toLowerCase()) {
            case "give" -> {
                if (!sender.hasPermission("wolbuild.wand.use")) {
                    sender.sendMessage("You do not have permission to receive a wand.");
                    return true;
                }
                wand.giveWand(player);
                sender.sendMessage("Wand given.");
            }
            case "material" -> {
                if (!sender.hasPermission("wolbuild.wand.manage")) {
                    sender.sendMessage("You do not have permission to change the wand configuration.");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage("Usage: /" + label + " wand material <material>");
                    return true;
                }
                WandSettings current = wand.settings();
                wand.updateSettings(new WandSettings(args[2].toUpperCase(java.util.Locale.ROOT),
                        current.showSelection(), current.showCoordinates()));
                sender.sendMessage("Wand item set to " + args[2].toUpperCase(java.util.Locale.ROOT) + ".");
            }
            default -> sender.sendMessage("Usage: /" + label + " wand [give|material <material>]");
        }
        return true;
    }

    private boolean handlePatterns(CommandSender sender, String label, String[] args) {
        Optional<PatternService> patternsOpt = bootstrap.services().get(PatternService.class);
        if (patternsOpt.isEmpty()) {
            sender.sendMessage("The pattern library is currently unavailable.");
            return true;
        }
        PatternService patterns = patternsOpt.get();

        if (args.length == 1) {
            sender.sendMessage("Usage: /" + label + " patterns [list|create <name> <category> <pattern>|delete <name>|duplicate <name> <newName>]");
            return true;
        }

        switch (args[1].toLowerCase()) {
            case "list" -> {
                List<PatternRecord> records = patterns.list();
                if (records.isEmpty()) {
                    sender.sendMessage("No patterns saved.");
                } else {
                    records.forEach(record -> sender.sendMessage(record.name() + " [" + record.category() + "]"));
                }
            }
            case "create" -> {
                if (!sender.hasPermission("wolbuild.patterns.manage")) {
                    sender.sendMessage("You do not have permission to manage patterns.");
                    return true;
                }
                if (args.length < 5) {
                    sender.sendMessage("Usage: /" + label + " patterns create <name> <category> <pattern>");
                    return true;
                }
                UUID createdBy = sender instanceof Player player ? player.getUniqueId() : null;
                List<PatternBlock> blocks = parsePatternInput(args[4]);
                SavePatternResult result = patterns.create(createdBy, new SavePatternRequest(args[2], args[3], blocks));
                sender.sendMessage(result.success()
                        ? "Pattern '" + args[2] + "' created."
                        : "Failed: " + result.reasonCode() + " - " + result.message());
            }
            case "delete" -> {
                if (!sender.hasPermission("wolbuild.patterns.manage")) {
                    sender.sendMessage("You do not have permission to manage patterns.");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage("Usage: /" + label + " patterns delete <name>");
                    return true;
                }
                Optional<PatternRecord> match = findByName(patterns, args[2]);
                if (match.isEmpty()) {
                    sender.sendMessage("No pattern named '" + args[2] + "'.");
                } else {
                    sender.sendMessage(patterns.delete(match.get().id()) ? "Pattern deleted." : "Delete failed.");
                }
            }
            case "duplicate" -> {
                if (!sender.hasPermission("wolbuild.patterns.manage")) {
                    sender.sendMessage("You do not have permission to manage patterns.");
                    return true;
                }
                if (args.length < 4) {
                    sender.sendMessage("Usage: /" + label + " patterns duplicate <name> <newName>");
                    return true;
                }
                Optional<PatternRecord> match = findByName(patterns, args[2]);
                if (match.isEmpty()) {
                    sender.sendMessage("No pattern named '" + args[2] + "'.");
                } else {
                    sender.sendMessage(patterns.duplicate(match.get().id(), args[3]).isPresent()
                            ? "Pattern duplicated as '" + args[3] + "'."
                            : "Duplicate failed.");
                }
            }
            default -> sender.sendMessage("Usage: /" + label + " patterns [list|create|delete|duplicate]");
        }
        return true;
    }

    private static Optional<PatternRecord> findByName(PatternService patterns, String name) {
        return patterns.list().stream().filter(record -> record.name().equalsIgnoreCase(name)).findFirst();
    }

    /** Parses WorldEdit pattern syntax like {@code "50%stone_bricks,50%cobblestone"} or a bare {@code "stone"}. */
    private static List<PatternBlock> parsePatternInput(String raw) {
        List<PatternBlock> blocks = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int percentIndex = trimmed.indexOf('%');
            if (percentIndex > 0) {
                try {
                    double weight = Double.parseDouble(trimmed.substring(0, percentIndex));
                    blocks.add(new PatternBlock(trimmed.substring(percentIndex + 1), weight));
                    continue;
                } catch (NumberFormatException ignored) {
                    // falls through to the bare-blockId case below
                }
            }
            blocks.add(new PatternBlock(trimmed, 100));
        }
        return blocks;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase();
            return SUBCOMMANDS.stream().filter(s -> s.startsWith(prefix)).toList();
        }
        if (args.length == 2) {
            String prefix = args[1].toLowerCase();
            if (args[0].equalsIgnoreCase("wand")) {
                return WAND_SUBCOMMANDS.stream().filter(s -> s.startsWith(prefix)).toList();
            }
            if (args[0].equalsIgnoreCase("patterns")) {
                return PATTERN_SUBCOMMANDS.stream().filter(s -> s.startsWith(prefix)).toList();
            }
        }
        return List.of();
    }
}
