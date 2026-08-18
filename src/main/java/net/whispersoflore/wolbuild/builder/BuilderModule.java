package net.whispersoflore.wolbuild.builder;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.ConfigManager;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;

/**
 * The first real feature module (docs/ARCHITECTURE_REVIEW.md module layout:
 * "Builder"). Required-integration policy (docs/DEPENDENCIES.md: "Fail
 * clearly and do not enable operational modules when absent/incompatible")
 * is enforced simply by requiring {@link WorldEditService} and
 * {@link AuthorizationService} from the registry -- if either is missing
 * because WorldEdit or LuckPerms probed unhealthy, {@link ServiceRegistry#require}
 * throws, {@code ModuleManager} catches it, logs clearly, and marks this
 * module FAILED without affecting plugin startup or any other module. No
 * bespoke absence-handling code needed here; this is the same
 * failure-isolation contract every module gets for free.
 */
public final class BuilderModule implements Module {

    private final Server server;

    public BuilderModule(Server server) {
        this.server = server;
    }

    @Override
    public String id() {
        return "builder";
    }

    @Override
    public String name() {
        return "Builder Engine";
    }

    @Override
    public void enable(ServiceRegistry services) {
        WorldEditService worldEdit = services.require(WorldEditService.class);
        AuthorizationService authorization = services.require(AuthorizationService.class);
        WolLogger logger = services.require(WolLogger.class);
        ConfigManager config = services.require(ConfigManager.class);

        BuilderEngine engine = new BuilderEngine(
                new BuilderSessionManager(), authorization, worldEdit, server, logger, config.tools());
        services.register(BuilderService.class, engine);
    }

    @Override
    public void disable() {
        // Sessions are in-memory only and end implicitly with the plugin;
        // nothing durable to flush here yet.
    }
}
