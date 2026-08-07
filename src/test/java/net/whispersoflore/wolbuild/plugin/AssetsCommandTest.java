package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.Page;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.gui.AssetMenu;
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
class AssetsCommandTest {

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
    private AssetService assets;
    @Mock
    private FavoritesService favorites;

    private final ServiceRegistry services = new ServiceRegistry();
    private AssetsCommand assetsCommand;

    @BeforeEach
    void setUp() {
        lenient().when(bootstrap.services()).thenReturn(services);
        lenient().when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        assetsCommand = new AssetsCommand(bootstrap);
    }

    @Test
    void consoleSenderIsRejected() {
        assetsCommand.onCommand(consoleSender, command, "assets", new String[0]);

        verify(consoleSender).sendMessage("This command can only be used by players.");
    }

    @Test
    void noArgsOpensAssetMenuWhenAvailable() {
        services.register(GuiService.class, gui);

        assetsCommand.onCommand(player, command, "assets", new String[0]);

        verify(gui).openMenu(player, AssetMenu.ID);
    }

    @Test
    void noArgsReportsUnavailableWhenGuiServiceIsMissing() {
        assetsCommand.onCommand(player, command, "assets", new String[0]);

        verify(player).sendMessage("The asset library GUI is currently unavailable.");
    }

    @Test
    void listReportsUnavailableWhenAssetServiceIsMissing() {
        assetsCommand.onCommand(player, command, "assets", new String[]{"list"});

        verify(player).sendMessage("Asset Library is currently unavailable (check LuckPerms).");
    }

    @Test
    void listCallsSearchWithAllFilter() {
        services.register(AssetService.class, assets);
        when(assets.search(AssetQuery.all(), 0, 10)).thenReturn(new Page<AssetRecord>(List.of(), 0, 10, 0));

        assetsCommand.onCommand(player, command, "assets", new String[]{"list"});

        verify(assets).search(AssetQuery.all(), 0, 10);
        verify(player).sendMessage("No assets found.");
    }

    @Test
    void favoritesReportsUnavailableWhenFavoritesServiceIsMissing() {
        assetsCommand.onCommand(player, command, "assets", new String[]{"favorites"});

        verify(player).sendMessage("Favorites are currently unavailable (check LuckPerms).");
    }

    @Test
    void favoritesDelegatesToTheFavoritesService() {
        services.register(FavoritesService.class, favorites);
        when(favorites.list(player.getUniqueId())).thenReturn(List.of());

        assetsCommand.onCommand(player, command, "assets", new String[]{"favorites"});

        verify(favorites).list(player.getUniqueId());
    }
}
