package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.WOLBuildAPI;
import net.whispersoflore.wolbuild.api.WOLBuildApiSnapshot;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.authorization.LayeredAuthorizationService;
import net.whispersoflore.wolbuild.core.ConfigManager;
import net.whispersoflore.wolbuild.core.ModuleManager;
import net.whispersoflore.wolbuild.core.PluginContext;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.integrations.IntegrationManager;
import net.whispersoflore.wolbuild.integrations.LuckPermsHook;
import net.whispersoflore.wolbuild.integrations.WorldEditHook;
import net.whispersoflore.wolbuild.storage.AuditRepository;
import net.whispersoflore.wolbuild.storage.DatabaseProvider;
import net.whispersoflore.wolbuild.storage.SqliteAuditRepository;
import net.whispersoflore.wolbuild.storage.SqliteDatabaseProvider;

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
    private LuckPermsHook luckPerms;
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
        luckPerms = new LuckPermsHook();
        integrations.register(luckPerms);
        integrations.probeAll(ctx.getServer());
        services.register(IntegrationService.class, integrations);

        if (!integrations.requiredIntegrationsHealthy()) {
            logger.warn("One or more required integrations are unavailable. "
                    + "WOLBuild will still enable, but operational modules will refuse to enable until this is resolved.");
        }

        // 3: storage contracts (ADR-008) and layered authorization (ADR-007).
        database = new SqliteDatabaseProvider(
                new File(ctx.getDataFolder(), configManager.database().file()), logger);
        database.connect(List.of(SqliteAuditRepository.MIGRATION));
        AuditRepository audit = new SqliteAuditRepository(database);
        services.register(DatabaseProvider.class, database);
        services.register(AuditRepository.class, audit);

        integrations.status(LuckPermsHook.ID)
                .filter(status -> status.health() == IntegrationHealth.AVAILABLE)
                .ifPresentOrElse(
                        status -> {
                            luckPerms.connect();
                            services.register(AuthorizationService.class,
                                    new LayeredAuthorizationService(luckPerms, audit, logger));
                        },
                        () -> logger.warn("LuckPerms is unavailable; authorization service is not registered. "
                                + "Operational modules that require it will refuse to enable."));

        // 4: register core modules and primary adapters. No feature modules
        // are registered yet -- Phase 4 (Builder Engine) is the first to add one.
        modules = new ModuleManager(services, logger);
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
