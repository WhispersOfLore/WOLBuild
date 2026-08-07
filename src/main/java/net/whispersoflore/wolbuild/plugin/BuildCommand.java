package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.builder.BuilderSession;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.gui.BuilderMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

/**
 * {@code /build [on|off|info]} (docs/COMMANDS.md). A thin entry point only
 * -- every branch just looks up a service from the registry and calls it;
 * no session/permission logic lives here (that's {@link BuilderService}'s
 * job, which re-checks {@code wolbuild.builder.mode} itself). No args opens
 * {@link BuilderMenu} through {@link GuiService} instead of duplicating its
 * session-lifecycle buttons as chat output.
 */
public final class BuildCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("on", "off", "info");

    private final WOLBuildBootstrap bootstrap;

    public BuildCommand(WOLBuildBootstrap bootstrap) {
        this.bootstrap = bootstrap;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 0) {
            Optional<GuiService> gui = bootstrap.services().get(GuiService.class);
            if (gui.isEmpty()) {
                sender.sendMessage("The builder GUI is currently unavailable.");
                return true;
            }
            gui.get().openMenu(player, BuilderMenu.ID);
            return true;
        }

        Optional<BuilderService> builder = bootstrap.services().get(BuilderService.class);
        if (builder.isEmpty()) {
            sender.sendMessage("Builder Engine is currently unavailable (check WorldEdit/LuckPerms).");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "on" -> report(sender, builder.get().startSession(player));
            case "off" -> report(sender, builder.get().endSession(player.getUniqueId(), BuilderSessionEndReason.PLAYER_REQUEST));
            case "info" -> {
                Optional<BuilderSession> session = builder.get().activeSession(player.getUniqueId());
                if (session.isEmpty()) {
                    sender.sendMessage("No active builder session.");
                } else {
                    BuilderSession s = session.get();
                    sender.sendMessage("Builder session active since " + s.startedAt()
                            + " -- tool: " + (s.activeTool() != null ? s.activeTool() : "none")
                            + ", selection: " + (s.selection() != null ? "set" : "none"));
                }
            }
            default -> sender.sendMessage("Usage: /" + label + " [on|off|info]");
        }
        return true;
    }

    private void report(CommandSender sender, BuilderResult result) {
        sender.sendMessage(result.success() ? "OK: " + result.reasonCode() : "Failed: " + result.reasonCode() + " - " + result.message());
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
