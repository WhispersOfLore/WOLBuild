package net.whispersoflore.wolbuild.wand;

import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.core.ConfigManager;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * The Wand module (docs/features/WorldEdit-Tools.md "Wand"). Requires
 * {@link BuilderService} for the click listener -- if it's missing
 * (WorldEdit/LuckPerms unhealthy), this module fails and is isolated the
 * same way every other module is; the wand item itself is meaningless
 * without something to route clicks into. Registers before {@code GuiModule}
 * (docs/ARCHITECTURE.md "Modules should not directly depend on other
 * modules") so {@code GuiModule} can optionally build a Wand menu on top of
 * {@link WandService}, not the other way around.
 */
public final class WandModule implements Module {

    private final Server server;
    private final Plugin plugin;

    public WandModule(Server server, Plugin plugin) {
        this.server = server;
        this.plugin = plugin;
    }

    @Override
    public String id() {
        return "wand";
    }

    @Override
    public String name() {
        return "Selection Wand";
    }

    @Override
    public void enable(ServiceRegistry services) {
        ConfigManager config = services.require(ConfigManager.class);
        BuilderService builder = services.require(BuilderService.class);

        WandManager manager = new WandManager(config, plugin);
        server.getPluginManager().registerEvents(new WandListener(builder, manager), plugin);
        services.register(WandService.class, manager);
    }

    @Override
    public void disable() {
        // No durable in-memory state; settings are already persisted via ConfigManager.
    }
}
