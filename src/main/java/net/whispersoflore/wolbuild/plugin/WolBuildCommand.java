package net.whispersoflore.wolbuild.plugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

/**
 * {@code /wolbuild} command fallback (docs/COMMANDS.md). GUI opening
 * (README.md "Open the primary WOLBuild interface") arrives with the GUI
 * framework in Phase 5; until then the bare command reports basic status.
 * {@code reload} and {@code debug} match the permission nodes declared in
 * docs/PERMISSIONS.md ({@code wolbuild.reload}, {@code wolbuild.admin}).
 */
public final class WolBuildCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload", "debug");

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
            default -> {
                sender.sendMessage("Usage: /" + label + " [reload|debug]");
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase();
            return SUBCOMMANDS.stream().filter(s -> s.startsWith(prefix)).toList();
        }
        return List.of();
    }
}
