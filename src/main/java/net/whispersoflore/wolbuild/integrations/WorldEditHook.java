package net.whispersoflore.wolbuild.integrations;

import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * Required primary integration (docs/DEPENDENCIES.md, docs/references/WorldEdit.md).
 * {@link #probe} only detects presence through Bukkit's {@code PluginManager}
 * and never imports WorldEdit's own classes anywhere in this class -- not
 * just in {@link #probe} itself.
 * <p>
 * This split (detection-only hook + separate {@link WorldEditAdapter} for
 * the real capability) exists because JVM bytecode verification resolves
 * every type referenced anywhere in a class's methods at class-link time
 * (i.e. as soon as the class is first instantiated), not lazily per method
 * call. A single class mixing safe detection with real WorldEdit API calls
 * would throw {@code NoClassDefFoundError} merely from {@code new
 * WorldEditHook()} -- which {@link IntegrationManager#register} does
 * unconditionally -- if WorldEdit's jar is genuinely absent from the
 * server, defeating the entire "WOLBuild still enables without it" rule.
 * Confirmed empirically while building the Phase 3 adapter; the same fix
 * was applied retroactively to {@code LuckPermsHook} (see memory/decisions.md).
 * {@link WorldEditAdapter} is only ever constructed by
 * {@code WOLBuildBootstrap} after this hook's probe already reported
 * WorldEdit {@code AVAILABLE}, so its WorldEdit-referencing methods are
 * never linked unless WorldEdit is actually present.
 */
public final class WorldEditHook implements IntegrationHook {

    public static final String ID = "worldedit";
    public static final String DISPLAY_NAME = "WorldEdit";
    static final String PLUGIN_NAME = "WorldEdit";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String displayName() {
        return DISPLAY_NAME;
    }

    @Override
    public boolean required() {
        return true;
    }

    @Override
    public IntegrationStatus probe(Server server) {
        Plugin plugin = server.getPluginManager().getPlugin(PLUGIN_NAME);
        if (plugin == null) {
            return IntegrationStatus.unavailable(ID, DISPLAY_NAME, true,
                    "WorldEdit is not installed. Building/placement modules will not enable.");
        }
        if (!plugin.isEnabled()) {
            return IntegrationStatus.unavailable(ID, DISPLAY_NAME, true,
                    "WorldEdit is installed but not enabled.");
        }
        return IntegrationStatus.available(ID, DISPLAY_NAME, true, plugin.getPluginMeta().getVersion());
    }
}
