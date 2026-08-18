package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.WOLBuildAPI;
import net.whispersoflore.wolbuild.api.WOLBuildApiSnapshot;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.asset.AssetModule;
import net.whispersoflore.wolbuild.authorization.LayeredAuthorizationService;
import net.whispersoflore.wolbuild.builder.BuilderModule;
import net.whispersoflore.wolbuild.core.ConfigManager;
import net.whispersoflore.wolbuild.core.ModuleManager;
import net.whispersoflore.wolbuild.core.PluginContext;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.gui.GuiModule;
import net.whispersoflore.wolbuild.integrations.IntegrationManager;
import net.whispersoflore.wolbuild.integrations.LuckPermsHook;
import net.whispersoflore.wolbuild.integrations.LuckPermsPermissionResolver;
import net.whispersoflore.wolbuild.integrations.WeGoHook;
import net.whispersoflore.wolbuild.integrations.WorldEditAdapter;
import net.whispersoflore.wolbuild.integrations.WorldEditHook;
import net.whispersoflore.wolbuild.pattern.PatternModule;
import net.whispersoflore.wolbuild.project.ProjectModule;
import net.whispersoflore.wolbuild.schematic.SchematicModule;
import net.whispersoflore.wolbuild.visualization.VisualizationModule;
import net.whispersoflore.wolbuild.wand.WandModule;
import net.whispersoflore.wolbuild.storage.AssetRepository;
import net.whispersoflore.wolbuild.storage.AuditRepository;
import net.whispersoflore.wolbuild.storage.DatabaseProvider;
import net.whispersoflore.wolbuild.storage.FavoritesRepository;
import net.whispersoflore.wolbuild.storage.ProjectRepository;
import net.whispersoflore.wolbuild.storage.RecentsRepository;
import net.whispersoflore.wolbuild.storage.SchematicRepository;
import net.whispersoflore.wolbuild.storage.SqliteAssetRepository;
import net.whispersoflore.wolbuild.storage.SqliteAuditRepository;
import net.whispersoflore.wolbuild.storage.SqliteDatabaseProvider;
import net.whispersoflore.wolbuild.storage.SqliteFavoritesRepository;
import net.whispersoflore.wolbuild.storage.SqliteProjectRepository;
import net.whispersoflore.wolbuild.storage.SqliteRecentsRepository;
import net.whispersoflore.wolbuild.storage.SqliteSchematicRepository;
import net.whispersoflore.wolbuild.storage.SqliteWeGoMappingRepository;
import net.whispersoflore.wolbuild.storage.WeGoMappingRepository;
import net.whispersoflore.wolbuild.wego.WeGoModule;

import java.io.File;
import java.util.List;

/**
 * The plugin-layer composer: implements the loading order from
 * docs/ARCHITECTURE_AUDIT.md / docs/DEPENDENCIES.md ("Loading order") by
 * wiring core services, integration adapters, and (eventually) modules
 * together. Kept independent of {@code JavaPlugin} so it is unit-testable
 * against a fake {@link PluginContext} without a live server.
 */
public final class WOLBuildBootstrap {

    private final PluginContext ctx;

    private ConfigManager configManager;
    private WolLogger logger;
    private ServiceRegistry services;
    private IntegrationManager integrations;
    private DatabaseProvider database;
    private ModuleManager modules;

    public WOLBuildBootstrap(PluginContext ctx) {
        this.ctx = ctx;
    }

    public void enable() {
        // 1: configuration.
        configManager = new ConfigManager(ctx);
        configManager.load();

        logger = new WolLogger(ctx.getLogger(), () -> configManager.core().debug());

        services = new ServiceRegistry();
        services.register(ConfigManager.class, configManager);
        services.register(WolLogger.class, logger);

        // 2: validate WorldEdit and LuckPerms availability/API compatibility.
        integrations = new IntegrationManager(logger);
        integrations.register(new WorldEditHook());
        integrations.register(new LuckPermsHook());
        integrations.register(new WeGoHook());
        integrations.probeAll(ctx.getServer());
        services.register(IntegrationService.class, integrations);

        if (!integrations.requiredIntegrationsHealthy()) {
            logger.warn("One or more required integrations are unavailable. "
                    + "WOLBuild will still enable, but operational modules will refuse to enable until this is resolved.");
        }

        integrations.status(WorldEditHook.ID)
                .filter(status -> status.health() == IntegrationHealth.AVAILABLE)
                .ifPresentOrElse(
                        status -> services.register(WorldEditService.class, new WorldEditAdapter()),
                        () -> logger.warn("WorldEdit is unavailable; WorldEditService is not registered. "
                                + "Operational building/placement modules that require it will refuse to enable."));

        // 3: storage contracts (ADR-008) and layered authorization (ADR-007).
        // Every storage-owning feature's migration is listed here, in one
        // ascending-version sequence, since DatabaseProvider.connect() runs
        // migrations once, before any module (which enables later, in step 4)
        // gets a chance to contribute one of its own.
        database = new SqliteDatabaseProvider(
                new File(ctx.getDataFolder(), configManager.database().file()), logger);
        database.connect(List.of(SqliteAuditRepository.MIGRATION, SqliteSchematicRepository.MIGRATION,
                SqliteAssetRepository.MIGRATION, SqliteFavoritesRepository.MIGRATION, SqliteRecentsRepository.MIGRATION,
                SqliteProjectRepository.MIGRATION, SqliteSchematicRepository.ADD_PROJECT_ID_MIGRATION,
                SqliteAssetRepository.ADD_PROJECT_ID_MIGRATION, SqliteWeGoMappingRepository.MIGRATION));
        AuditRepository audit = new SqliteAuditRepository(database);
        SchematicRepository schematics = new SqliteSchematicRepository(
                database, new File(ctx.getDataFolder(), "schematics"));
        AssetRepository assets = new SqliteAssetRepository(database);
        FavoritesRepository favorites = new SqliteFavoritesRepository(database);
        RecentsRepository recents = new SqliteRecentsRepository(database);
        ProjectRepository projects = new SqliteProjectRepository(database);
        WeGoMappingRepository weGoMappings = new SqliteWeGoMappingRepository(database);
        services.register(DatabaseProvider.class, database);
        services.register(AuditRepository.class, audit);
        services.register(SchematicRepository.class, schematics);
        services.register(AssetRepository.class, assets);
        services.register(FavoritesRepository.class, favorites);
        services.register(RecentsRepository.class, recents);
        services.register(ProjectRepository.class, projects);
        services.register(WeGoMappingRepository.class, weGoMappings);

        integrations.status(LuckPermsHook.ID)
                .filter(status -> status.health() == IntegrationHealth.AVAILABLE)
                .ifPresentOrElse(
                        status -> services.register(AuthorizationService.class,
                                new LayeredAuthorizationService(LuckPermsPermissionResolver.connect(), audit, logger)),
                        () -> logger.warn("LuckPerms is unavailable; authorization service is not registered. "
                                + "Operational modules that require it will refuse to enable."));

        // 4: register core modules and primary adapters. BuilderModule is the
        // first real feature module; it refuses to enable (FAILED, logged,
        // isolated by ModuleManager) unless WorldEditService and
        // AuthorizationService are both present in the registry above.
        // GuiModule is registered LAST (player-experience layer): it presents
        // every other feature module's service (Builder/Schematic/Asset/
        // Project/WeGo), each looked up optionally, so every other module
        // must have already had its chance to enable or fail first -- see
        // GuiModule's own javadoc for why this differs from the Phase 5
        // "register right after BuilderModule" ordering.
        modules = new ModuleManager(services, logger);
        modules.register(new BuilderModule(ctx.getServer()));
        modules.register(new SchematicModule(ctx.getServer()));
        modules.register(new AssetModule());
        modules.register(new ProjectModule(ctx.getServer()));
        modules.register(new WeGoModule());
        modules.register(new PatternModule(ctx.getDataFolder()));
        modules.register(new WandModule(ctx.getServer(), ctx.asPlugin()));
        modules.register(new VisualizationModule(ctx.getServer(), ctx.asPlugin()));
        modules.register(new GuiModule(ctx.getServer(), ctx.asPlugin()));
        services.register(ModuleManager.class, modules);
        modules.enableAll();

        // 6: publish the health report and open the API.
        WOLBuildAPI.install(new WOLBuildApiSnapshot(integrations));
        Diagnostics.summary(ctx.getName(), ctx.getVersion(), modules, integrations, database).forEach(logger::info);
    }

    public void disable() {
        if (modules != null) {
            modules.disableAll();
        }
        if (database != null) {
            database.close();
        }
        WOLBuildAPI.uninstall();
        if (services != null) {
            services.clear();
        }
        if (logger != null) {
            logger.info(ctx.getName() + " disabled.");
        }
    }

    public void reloadConfig() {
        configManager.reload();
        logger.info("Configuration reloaded.");
    }

    public List<String> debugReport() {
        return Diagnostics.summary(ctx.getName(), ctx.getVersion(), modules, integrations, database);
    }

    /** Package-visible for tests; modules look services up through {@link ServiceRegistry} instead. */
    ServiceRegistry services() {
        return services;
    }
}
