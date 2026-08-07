package net.whispersoflore.wolbuild.project;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.ProjectRepository;
import org.bukkit.Server;

/**
 * The Project System module. Requires {@link AuthorizationService} +
 * {@link ProjectRepository} -- not {@code WorldEditService}, same
 * reasoning as {@code AssetModule}: projects are team/role context, not a
 * WorldEdit capability.
 */
public final class ProjectModule implements Module {

    private final Server server;

    public ProjectModule(Server server) {
        this.server = server;
    }

    @Override
    public String id() {
        return "project";
    }

    @Override
    public String name() {
        return "Project System";
    }

    @Override
    public void enable(ServiceRegistry services) {
        AuthorizationService authorization = services.require(AuthorizationService.class);
        ProjectRepository repository = services.require(ProjectRepository.class);
        WolLogger logger = services.require(WolLogger.class);

        services.register(ProjectService.class, new ProjectManager(authorization, repository, server, logger));
    }

    @Override
    public void disable() {
        // Nothing durable to flush; all state already lives in storage.
    }
}
