package net.whispersoflore.wolbuild.schematic;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.SchematicRepository;
import org.bukkit.Server;

/**
 * The Schematic System module (ADR-005). Required-integration policy:
 * {@link #enable} requires {@link WorldEditService} and {@link AuthorizationService}
 * from the registry -- same failure-isolation contract as {@code BuilderModule}/
 * {@code GuiModule}. {@link SchematicRepository} is a core storage service
 * (constructed in {@code WOLBuildBootstrap} alongside {@code AuditRepository},
 * always available once storage connects), also required here since a
 * schematic system with nowhere to durably save is not operational.
 */
public final class SchematicModule implements Module {

    private final Server server;

    public SchematicModule(Server server) {
        this.server = server;
    }

    @Override
    public String id() {
        return "schematic";
    }

    @Override
    public String name() {
        return "Schematic System";
    }

    @Override
    public void enable(ServiceRegistry services) {
        WorldEditService worldEdit = services.require(WorldEditService.class);
        AuthorizationService authorization = services.require(AuthorizationService.class);
        SchematicRepository repository = services.require(SchematicRepository.class);
        WolLogger logger = services.require(WolLogger.class);

        SchematicManager manager = new SchematicManager(
                worldEdit, authorization, repository, new PendingPlacementTracker(), server, logger);
        services.register(SchematicService.class, manager);
    }

    @Override
    public void disable() {
        // Pending (unconfirmed) placements are in-memory only and are discarded with the plugin.
    }
}
