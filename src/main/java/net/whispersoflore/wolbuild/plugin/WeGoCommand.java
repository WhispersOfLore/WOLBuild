package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.wego.DefineMappingRequest;
import net.whispersoflore.wolbuild.api.wego.MappingAuthorityMode;
import net.whispersoflore.wolbuild.api.wego.MappingResult;
import net.whispersoflore.wolbuild.api.wego.WeGoMapping;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.gui.WeGoMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * {@code /wego [list|define <externalType> <externalId> <localType>
 * <localId> [authorityMode]|remove <mappingId>]}. Admin tooling for
 * {@link WeGoMappingService} -- every subcommand is permission-gated by
 * the service itself ({@code wolbuild.admin}, per Phase 9). Mapping
 * management works regardless of whether the WeGo plugin is currently
 * installed (Phase 9 decision: the mapping service never calls WeGo at
 * all); {@link WeGoMenu} additionally shows the live WeGo plugin's health.
 */
public final class WeGoCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("list", "define", "remove");

    private final WOLBuildBootstrap bootstrap;

    public WeGoCommand(WOLBuildBootstrap bootstrap) {
        this.bootstrap = bootstrap;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Optional<WeGoMappingService> mappings = bootstrap.services().get(WeGoMappingService.class);
        if (mappings.isEmpty()) {
            sender.sendMessage("WeGo mapping management is currently unavailable (check LuckPerms).");
            return true;
        }
        WeGoMappingService service = mappings.get();

        if (args.length == 0) {
            Optional<GuiService> gui = bootstrap.services().get(GuiService.class);
            if (gui.isEmpty()) {
                sender.sendMessage("The WeGo GUI is currently unavailable.");
                return true;
            }
            gui.get().openMenu(player, WeGoMenu.ID);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                List<WeGoMapping> list = service.list(player);
                if (list.isEmpty()) {
                    sender.sendMessage("No mappings defined (or you lack permission to view them).");
                } else {
                    list.forEach(mapping -> sender.sendMessage(
                            mapping.externalType() + ":" + mapping.externalId() + " -> "
                                    + mapping.localType() + ":" + mapping.localId() + " (" + mapping.authorityMode() + ")"));
                }
            }
            case "define" -> handleDefine(sender, player, service, args);
            case "remove" -> {
                if (args.length < 2) {
                    sender.sendMessage("Usage: /" + label + " remove <mappingId>");
                    return true;
                }
                UUID mappingId;
                try {
                    mappingId = UUID.fromString(args[1]);
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("'" + args[1] + "' is not a valid id.");
                    return true;
                }
                MappingResult result = service.remove(player, mappingId);
                sender.sendMessage(result.success() ? "Mapping removed." : "Failed: " + result.reasonCode() + " - " + result.message());
            }
            default -> sender.sendMessage("Usage: /" + label + " [list|define|remove]");
        }
        return true;
    }

    private void handleDefine(CommandSender sender, Player player, WeGoMappingService service, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /wego define <externalType> <externalId> <localType> <localId> [authorityMode]");
            return;
        }
        UUID localId;
        try {
            localId = UUID.fromString(args[4]);
        } catch (IllegalArgumentException e) {
            sender.sendMessage("'" + args[4] + "' is not a valid local id.");
            return;
        }
        MappingAuthorityMode authorityMode = null;
        if (args.length >= 6) {
            try {
                authorityMode = MappingAuthorityMode.valueOf(args[5].toUpperCase());
            } catch (IllegalArgumentException e) {
                sender.sendMessage("Unknown authority mode '" + args[5] + "'. Valid values: " + List.of(MappingAuthorityMode.values()));
                return;
            }
        }
        MappingResult result = service.define(player, new DefineMappingRequest(args[1], args[2], args[3], localId, authorityMode));
        sender.sendMessage(result.success()
                ? "Mapping defined (id " + result.mapping().id() + ")."
                : "Failed: " + result.reasonCode() + " - " + result.message());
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
