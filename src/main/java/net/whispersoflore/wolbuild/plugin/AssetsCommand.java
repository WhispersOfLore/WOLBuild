package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.Page;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.gui.AssetMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

/**
 * {@code /assets [list|favorites]} (docs/COMMANDS.md). Free-text search is
 * deliberately not implemented as a command -- docs/COMMANDS.md's own
 * "Prefer GUI" philosophy calls out {@code /assets search castle} by name
 * as the wrong shape and points at the browser GUI instead; {@link AssetMenu}
 * covers filtering.
 */
public final class AssetsCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("list", "favorites");
    private static final int PAGE_SIZE = 10;

    private final WOLBuildBootstrap bootstrap;

    public AssetsCommand(WOLBuildBootstrap bootstrap) {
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
                sender.sendMessage("The asset library GUI is currently unavailable.");
                return true;
            }
            gui.get().openMenu(player, AssetMenu.ID);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                Optional<AssetService> assets = bootstrap.services().get(AssetService.class);
                if (assets.isEmpty()) {
                    sender.sendMessage("Asset Library is currently unavailable (check LuckPerms).");
                    return true;
                }
                Page<AssetRecord> page = assets.get().search(AssetQuery.all(), 0, PAGE_SIZE);
                if (page.items().isEmpty()) {
                    sender.sendMessage("No assets found.");
                } else {
                    page.items().forEach(record -> sender.sendMessage(record.name() + " (" + record.type() + ", " + record.id() + ")"));
                    sender.sendMessage("Page 1 of " + page.totalPages() + " -- open the GUI for more.");
                }
            }
            case "favorites" -> {
                Optional<FavoritesService> favorites = bootstrap.services().get(FavoritesService.class);
                if (favorites.isEmpty()) {
                    sender.sendMessage("Favorites are currently unavailable (check LuckPerms).");
                    return true;
                }
                List<FavoriteRecord> list = favorites.get().list(player.getUniqueId());
                if (list.isEmpty()) {
                    sender.sendMessage("You have no favorites yet.");
                } else {
                    list.forEach(entry -> sender.sendMessage(entry.resourceType() + ": " + entry.resourceId()));
                }
            }
            default -> sender.sendMessage("Usage: /" + label + " [list|favorites]");
        }
        return true;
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
