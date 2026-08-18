package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.asset.AssetService;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.catalog.FavoritesService;
import net.whispersoflore.wolbuild.api.catalog.RecentsService;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.api.pattern.PatternService;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import net.whispersoflore.wolbuild.api.schematic.SchematicService;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * The GUI presentation module (ADR-003). Requires only
 * {@link AuthorizationService} (the GUI framework's own permission-recheck
 * backbone, ADR-007 -- unrelated to any feature module) and the always-
 * registered {@link IntegrationService}/{@code WolLogger} from the
 * registry: if {@link AuthorizationService} is missing, {@code enable()}
 * throws, {@code ModuleManager} marks this module FAILED without affecting
 * plugin startup or any other module, same as every other module's
 * failure-isolation contract.
 * <p>
 * <b>Phase 10 cleanup</b>: this module previously also hard-required
 * {@link BuilderService}, which meant the entire GUI framework -- Asset,
 * Project, WeGo, Favorites, and Settings menus included, none of which
 * need {@code BuilderService} themselves -- disappeared whenever WorldEdit
 * was unavailable. Every feature menu is now independently gated on its
 * own backing service via {@link ServiceRegistry#get} (never
 * {@link ServiceRegistry#require}): Builder needs {@code BuilderService},
 * Schematic needs {@code SchematicService}, Asset needs {@code AssetService},
 * Project needs {@code ProjectService}, WeGo needs {@code WeGoMappingService}.
 * Settings and Favorites depend on nothing WorldEdit-related (Favorites
 * only needs {@code FavoritesService}; Schematic/Asset are optional
 * display-name resolvers with a raw-id fallback, see {@link FavoritesMenu}),
 * so they stay available whenever the GUI framework itself is. {@link MainMenu}
 * mirrors this: every slot is gated on {@link MenuRegistry#get} presence --
 * "hidden modules produce no dead entry" now applies to Builder's slot too,
 * not just the later additions.
 * <p>
 * Still registered <b>last</b> in {@code WOLBuildBootstrap} so every other
 * feature module has already had a chance to enable or fail by the time
 * this module looks their services up.
 */
public final class GuiModule implements Module {

    private final Server server;
    private final Plugin plugin;

    public GuiModule(Server server, Plugin plugin) {
        this.server = server;
        this.plugin = plugin;
    }

    @Override
    public String id() {
        return "gui";
    }

    @Override
    public String name() {
        return "GUI Framework";
    }

    @Override
    public void enable(ServiceRegistry services) {
        AuthorizationService authorization = services.require(AuthorizationService.class);
        IntegrationService integrations = services.require(IntegrationService.class);
        WolLogger logger = services.require(WolLogger.class);

        MenuRegistry registry = new MenuRegistry();
        MenuContextManager contexts = new MenuContextManager();
        NotificationDispatcher notifications = new NotificationDispatcher();
        GuiManager gui = new GuiManager(registry, contexts, authorization, notifications, server, logger);

        // Settings depends on nothing WorldEdit/feature-module-related, so it's
        // always available whenever the GUI framework itself is.
        registry.register(new SettingsMenu(authorization, integrations, gui));

        // WorldEdit Tools (docs/features/WorldEdit-Tools.md): the shared tracker
        // is created once regardless of which of these are present, since it's
        // stateless until something actually uses it. Pattern Library only needs
        // PatternService (always present -- PatternModule has no WorldEdit
        // dependency) so it's registered independently and stays reachable even
        // when Builder/WorldEdit is down, same "hidden modules produce no dead
        // entry, healthy ones don't vanish either" rule as every other menu here.
        ToolActionTracker toolActions = new ToolActionTracker();
        services.get(PatternService.class).ifPresent(patterns -> registry.register(
                new PatternLibraryMenu(patterns, services.get(BuilderService.class).orElse(null),
                        authorization, gui, notifications, toolActions)));

        services.get(BuilderService.class).ifPresent(builder -> {
            registry.register(new BuilderMenu(builder, gui, notifications));
            registry.register(new SelectionMenu(builder, gui, notifications, toolActions));
            registry.register(new MaskMenu(gui, toolActions));
            services.get(WandService.class)
                    .ifPresent(wand -> registry.register(new WandMenu(wand, authorization, gui, notifications)));
            registry.register(new WorldEditToolsMenu(gui, registry));
        });

        services.get(SchematicService.class)
                .ifPresent(schematics -> registry.register(new SchematicMenu(schematics, gui, notifications)));

        services.get(AssetService.class).ifPresent(assets -> {
            FavoritesService favorites = services.require(FavoritesService.class);
            RecentsService recents = services.require(RecentsService.class);
            registry.register(new AssetMenu(assets, favorites, recents, gui, notifications));
        });

        services.get(ProjectService.class).ifPresent(projects -> registry.register(new ProjectMenu(projects, gui)));

        services.get(WeGoMappingService.class)
                .ifPresent(mappings -> registry.register(new WeGoMenu(mappings, integrations, gui, notifications)));

        // Favorites' own real dependency is FavoritesService alone; Schematic/Asset
        // are optional display-name resolvers (FavoritesMenu falls back to the raw
        // resource id when either is absent), not hard prerequisites.
        services.get(FavoritesService.class).ifPresent(favorites -> {
            SchematicService schematics = services.get(SchematicService.class).orElse(null);
            AssetService assets = services.get(AssetService.class).orElse(null);
            registry.register(new FavoritesMenu(favorites, schematics, assets, gui, notifications));
        });

        // Registered last so every conditional slot above is already known.
        registry.register(new MainMenu(gui, registry, integrations));

        server.getPluginManager().registerEvents(new WolInventoryListener(gui), plugin);

        services.register(GuiService.class, gui);
        services.register(NotificationService.class, notifications);
    }

    @Override
    public void disable() {
        // No durable state; open inventories close naturally with the server/plugin shutdown.
    }
}
