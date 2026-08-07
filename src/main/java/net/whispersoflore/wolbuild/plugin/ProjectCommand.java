package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.project.CreateProjectRequest;
import net.whispersoflore.wolbuild.api.project.CreateProjectResult;
import net.whispersoflore.wolbuild.api.project.ProjectMembership;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectResult;
import net.whispersoflore.wolbuild.api.project.ProjectRole;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.gui.ProjectMenu;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * {@code /project [create <name>|list|info <id>|members <id>|addmember
 * <id> <player> <role>|removemember <id> <player>]}. docs/COMMANDS.md only
 * sketches {@code create/open/close/info/members} as "possible actions" --
 * {@code open}/{@code close} are deliberately not implemented (no
 * {@code ProjectSession} exists to open/close, see
 * docs/ARCHITECTURE_REVIEW.md "Post-Phase-8 clarification"; inventing one
 * here would be business logic in a command). {@code addmember}/{@code
 * removemember} are added beyond that sketch because {@link ProjectService}
 * already fully implements membership management (Phase 8) and it would
 * otherwise have no in-game entry point at all.
 */
public final class ProjectCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("create", "list", "info", "members", "addmember", "removemember");

    private final WOLBuildBootstrap bootstrap;

    public ProjectCommand(WOLBuildBootstrap bootstrap) {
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
                sender.sendMessage("The project GUI is currently unavailable.");
                return true;
            }
            gui.get().openMenu(player, ProjectMenu.ID);
            return true;
        }

        Optional<ProjectService> projects = bootstrap.services().get(ProjectService.class);
        if (projects.isEmpty()) {
            sender.sendMessage("Project System is currently unavailable (check LuckPerms).");
            return true;
        }
        ProjectService service = projects.get();

        switch (args[0].toLowerCase()) {
            case "create" -> {
                if (args.length < 2) {
                    sender.sendMessage("Usage: /" + label + " create <name>");
                    return true;
                }
                String name = String.join(" ", java.util.Arrays.asList(args).subList(1, args.length));
                CreateProjectResult result = service.create(player, new CreateProjectRequest(name));
                sender.sendMessage(result.success()
                        ? "Project '" + name + "' created (id " + result.record().id() + ")."
                        : "Failed: " + result.reasonCode() + " - " + result.message());
            }
            case "list" -> {
                List<ProjectRecord> owned = service.listForMember(player.getUniqueId());
                if (owned.isEmpty()) {
                    sender.sendMessage("You are not a member of any project.");
                } else {
                    owned.forEach(record -> sender.sendMessage(record.name() + " (" + record.id() + ")"));
                }
            }
            case "info" -> {
                Optional<UUID> id = parseId(sender, label, "info", args);
                if (id.isEmpty()) {
                    return true;
                }
                Optional<ProjectRecord> record = service.get(id.get());
                if (record.isEmpty()) {
                    sender.sendMessage("No project found with that id.");
                } else {
                    ProjectRecord r = record.get();
                    Optional<ProjectRole> role = service.roleOf(r.id(), player.getUniqueId());
                    sender.sendMessage(r.name() + " -- owner: " + r.owner() + ", status: " + r.status()
                            + ", your role: " + role.map(Enum::name).orElse("not a member"));
                }
            }
            case "members" -> {
                Optional<UUID> id = parseId(sender, label, "members", args);
                if (id.isEmpty()) {
                    return true;
                }
                List<ProjectMembership> members = service.listMembers(id.get());
                if (members.isEmpty()) {
                    sender.sendMessage("This project has no recorded members.");
                } else {
                    members.forEach(membership -> sender.sendMessage(
                            playerName(membership.playerId()) + ": " + membership.role()));
                }
            }
            case "addmember" -> {
                if (args.length < 4) {
                    sender.sendMessage("Usage: /" + label + " addmember <projectId> <player> <role>");
                    return true;
                }
                handleAddMember(sender, player, service, args);
            }
            case "removemember" -> {
                if (args.length < 3) {
                    sender.sendMessage("Usage: /" + label + " removemember <projectId> <player>");
                    return true;
                }
                handleRemoveMember(sender, player, service, args);
            }
            default -> sender.sendMessage("Usage: /" + label + " [create|list|info|members|addmember|removemember]");
        }
        return true;
    }

    private void handleAddMember(CommandSender sender, Player actor, ProjectService service, String[] args) {
        Optional<UUID> projectId = parseUuid(sender, args[1]);
        if (projectId.isEmpty()) {
            return;
        }
        Optional<UUID> targetId = resolvePlayer(sender, args[2]);
        if (targetId.isEmpty()) {
            return;
        }
        ProjectRole role;
        try {
            role = ProjectRole.valueOf(args[3].toUpperCase());
        } catch (IllegalArgumentException e) {
            sender.sendMessage("Unknown role '" + args[3] + "'. Valid roles: " + List.of(ProjectRole.values()));
            return;
        }
        ProjectResult result = service.addMember(actor, projectId.get(), targetId.get(), role);
        sender.sendMessage(result.success() ? "Member added." : "Failed: " + result.reasonCode() + " - " + result.message());
    }

    private void handleRemoveMember(CommandSender sender, Player actor, ProjectService service, String[] args) {
        Optional<UUID> projectId = parseUuid(sender, args[1]);
        if (projectId.isEmpty()) {
            return;
        }
        Optional<UUID> targetId = resolvePlayer(sender, args[2]);
        if (targetId.isEmpty()) {
            return;
        }
        ProjectResult result = service.removeMember(actor, projectId.get(), targetId.get());
        sender.sendMessage(result.success() ? "Member removed." : "Failed: " + result.reasonCode() + " - " + result.message());
    }

    private Optional<UUID> resolvePlayer(CommandSender sender, String nameOrId) {
        try {
            return Optional.of(UUID.fromString(nameOrId));
        } catch (IllegalArgumentException ignored) {
            // fall through to name lookup
        }
        OfflinePlayer target = Bukkit.getOfflinePlayerIfCached(nameOrId);
        if (target == null) {
            sender.sendMessage("Unknown player '" + nameOrId + "' (must have joined this server before).");
            return Optional.empty();
        }
        return Optional.of(target.getUniqueId());
    }

    private String playerName(UUID playerId) {
        String name = Bukkit.getOfflinePlayer(playerId).getName();
        return name != null ? name : playerId.toString();
    }

    private Optional<UUID> parseId(CommandSender sender, String label, String subcommand, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /" + label + " " + subcommand + " <id>");
            return Optional.empty();
        }
        return parseUuid(sender, args[1]);
    }

    private Optional<UUID> parseUuid(CommandSender sender, String raw) {
        try {
            return Optional.of(UUID.fromString(raw));
        } catch (IllegalArgumentException e) {
            sender.sendMessage("'" + raw + "' is not a valid id.");
            return Optional.empty();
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
