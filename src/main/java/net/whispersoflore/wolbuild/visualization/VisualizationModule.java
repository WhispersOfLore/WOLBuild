package net.whispersoflore.wolbuild.visualization;

import net.whispersoflore.wolbuild.api.visualization.VisualizationService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * The Visualization module (docs/adr/ADR-006, docs/features/WorldEdit-Tools.md
 * "Visual Selections"). Requires {@link WorldEditService}: there is no
 * selection to visualize without it.
 */
public final class VisualizationModule implements Module {

    private final Server server;
    private final Plugin plugin;

    public VisualizationModule(Server server, Plugin plugin) {
        this.server = server;
        this.plugin = plugin;
    }

    @Override
    public String id() {
        return "visualization";
    }

    @Override
    public String name() {
        return "Selection Visualization";
    }

    @Override
    public void enable(ServiceRegistry services) {
        WorldEditService worldEdit = services.require(WorldEditService.class);

        ParticleVisualizationService visualization = new ParticleVisualizationService(server, plugin);
        server.getPluginManager().registerEvents(new VisualizationListener(visualization, worldEdit), plugin);
        services.register(VisualizationService.class, visualization);
    }

    @Override
    public void disable() {
        // Scheduler tasks are cancelled by Paper automatically on plugin disable.
    }
}
