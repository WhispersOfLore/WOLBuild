package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.schematic.CommitPlacementResult;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.LoadSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicRequest;
import net.whispersoflore.wolbuild.api.schematic.SaveSchematicResult;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.gui.SchematicMenu;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * {@code /schematic [save <name>|load <id>|confirm <id>|list|info <id>]}
 * (docs/COMMANDS.md). No {@code delete} subcommand: {@link SchematicService}
 * has no delete method, and this layer calls existing services rather than
 * inventing new business logic.
 */
public final class SchematicCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("save", "load", "confirm", "list", "info");

    private final WOLBuildBootstrap bootstrap;

    public SchematicCommand(WOLBuildBootstrap bootstrap) {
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
                sender.sendMessage("The schematic GUI is currently unavailable.");
                return true;
            }
            gui.get().openMenu(player, SchematicMenu.ID);
            return true;
        }

        Optional<SchematicService> schematics = bootstrap.services().get(SchematicService.class);
        if (schematics.isEmpty()) {
            sender.sendMessage("Schematic System is currently unavailable (check WorldEdit/LuckPerms).");
            return true;
        }
        SchematicService service = schematics.get();

        switch (args[0].toLowerCase()) {
            case "save" -> {
                if (args.length < 2) {
                    sender.sendMessage("Usage: /" + label + " save <name>");
                    return true;
                }
                SaveSchematicResult result = service.save(player, new SaveSchematicRequest(args[1], SchematicScope.PERSONAL, List.of(), null));
                if (result.success()) {
                    sender.sendMessage("Schematic '" + args[1] + "' saved (id " + result.record().id() + ").");
                } else {
                    sender.sendMessage("Failed: " + result.reasonCode() + " - " + result.message());
                }
            }
            case "load" -> {
                Optional<UUID> id = parseId(sender, label, "load", args);
                if (id.isEmpty()) {
                    return true;
                }
                Location location = player.getLocation();
                BlockPosition target = new BlockPosition(location.getWorld().getName(),
                        location.getBlockX(), location.getBlockY(), location.getBlockZ());
                LoadSchematicResult result = service.load(player, new LoadSchematicRequest(id.get(), target));
                if (result.success()) {
                    sender.sendMessage("Placement prepared (id " + result.placement().placementId()
                            + "). Confirm with /" + label + " confirm " + result.placement().placementId());
                } else {
                    sender.sendMessage("Failed: " + result.reasonCode() + " - " + result.message());
                }
            }
            case "confirm" -> {
                Optional<UUID> id = parseId(sender, label, "confirm", args);
                if (id.isEmpty()) {
                    return true;
                }
                CommitPlacementResult result = service.confirm(player, id.get());
                sender.sendMessage(result.success()
                        ? "Placement committed (" + result.affectedBlocks() + " blocks)."
                        : "Failed: " + result.reasonCode() + " - " + result.message());
            }
            case "list" -> {
                List<SchematicRecord> owned = service.listByOwner(player.getUniqueId());
                if (owned.isEmpty()) {
                    sender.sendMessage("You have no saved schematics.");
                } else {
                    owned.forEach(record -> sender.sendMessage(record.name() + " (" + record.id() + ")"));
                }
            }
            case "info" -> {
                Optional<UUID> id = parseId(sender, label, "info", args);
                if (id.isEmpty()) {
                    return true;
                }
                Optional<SchematicRecord> record = service.get(id.get());
                if (record.isEmpty()) {
                    sender.sendMessage("No schematic found with that id.");
                } else {
                    SchematicRecord r = record.get();
                    sender.sendMessage(r.name() + " -- scope: " + r.scope() + ", dimensions: "
                            + r.dimensions().width() + "x" + r.dimensions().height() + "x" + r.dimensions().length());
                }
            }
            default -> sender.sendMessage("Usage: /" + label + " [save|load|confirm|list|info]");
        }
        return true;
    }

    private Optional<UUID> parseId(CommandSender sender, String label, String subcommand, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /" + label + " " + subcommand + " <id>");
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(args[1]));
        } catch (IllegalArgumentException e) {
            sender.sendMessage("'" + args[1] + "' is not a valid id.");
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
