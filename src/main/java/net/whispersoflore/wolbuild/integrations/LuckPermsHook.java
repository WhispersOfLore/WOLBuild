package net.whispersoflore.wolbuild.integrations;

import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * Required primary integration (docs/DEPENDENCIES.md). {@link #probe} only
 * detects presence through Bukkit's {@code PluginManager} and never imports
 * LuckPerms's own classes anywhere in this class -- not just in
 * {@link #probe} itself.
 * <p>
 * This split (detection-only hook + separate {@link LuckPermsPermissionResolver}
 * for the real capability) exists because JVM bytecode verification
 * resolves every type referenced anywhere in a class's methods at
 * class-link time (i.e. as soon as the class is first instantiated), not
 * lazily per method call. A single class mixing safe detection with real
 * LuckPerms API calls -- as this class did for the rest of Phase 2 --
 * would throw {@code NoClassDefFoundError} merely from {@code new
 * LuckPermsHook()} -- which {@link IntegrationManager#register} does
 * unconditionally -- if LuckPerms's jar is genuinely absent from the
 * server, defeating the entire "WOLBuild still enables without it" rule.
 * Confirmed empirically while building the Phase 3 {@code WorldEditHook}/
 * {@code WorldEditAdapter} split and fixed retroactively here (see
 * memory/decisions.md). {@link LuckPermsPermissionResolver} is only ever
 * constructed by {@code WOLBuildBootstrap} after this hook's probe already
 * reported LuckPerms {@code AVAILABLE}, so its LuckPerms-referencing
 * methods are never linked unless LuckPerms is actually present.
 */
public final class LuckPermsHook implements IntegrationHook {

    public static final String ID = "luckperms";
    public static final String DISPLAY_NAME = "LuckPerms";
    static final String PLUGIN_NAME = "LuckPerms";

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
                    "LuckPerms is not installed. Operational modules will not enable.");
        }
        if (!plugin.isEnabled()) {
            return IntegrationStatus.unavailable(ID, DISPLAY_NAME, true,
                    "LuckPerms is installed but not enabled.");
        }
        return IntegrationStatus.available(ID, DISPLAY_NAME, true, plugin.getPluginMeta().getVersion());
    }
}
