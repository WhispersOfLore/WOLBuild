package net.whispersoflore.wolbuild.integrations;

import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * Optional integration (docs/DEPENDENCIES.md, docs/features/WeGo-Integration.md).
 * {@link #probe} only detects presence through Bukkit's {@code PluginManager},
 * mirroring {@link WorldEditHook}'s detection-only split.
 * <p>
 * Unlike WorldEdit/LuckPerms, WeGo has no companion capability-adapter class
 * that imports the provider's own API types at all: docs/features/WeGo-Integration.md
 * and docs/ARCHITECTURE_REVIEW.md require "no source-code access assumption" and
 * that WOLBuild must never require WeGo classes at compile time -- there is no
 * {@code wego-api} artifact this project compiles against (contrast with
 * {@code worldedit-bukkit}/{@code luckperms-api} in {@code build.gradle.kts}).
 * The real Phase 9 capability ({@code WeGoMappingService}, see the {@code wego}
 * package) is therefore pure local bookkeeping -- it never calls into WeGo at
 * all, so it needs no separate adapter class the way {@link WorldEditHook}
 * needs {@code WorldEditAdapter}. This hook's health/version reporting is the
 * entire extent of WOLBuild's contact with the WeGo plugin.
 */
public final class WeGoHook implements IntegrationHook {

    public static final String ID = "wego";
    public static final String DISPLAY_NAME = "WeGo";
    static final String PLUGIN_NAME = "WeGo";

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
        return false;
    }

    @Override
    public IntegrationStatus probe(Server server) {
        Plugin plugin = server.getPluginManager().getPlugin(PLUGIN_NAME);
        if (plugin == null) {
            return IntegrationStatus.unavailable(ID, DISPLAY_NAME, false,
                    "WeGo is not installed. WOLBuild runs standalone; no core workflow depends on it.");
        }
        if (!plugin.isEnabled()) {
            return IntegrationStatus.unavailable(ID, DISPLAY_NAME, false, "WeGo is installed but not enabled.");
        }
        return IntegrationStatus.available(ID, DISPLAY_NAME, false, plugin.getPluginMeta().getVersion());
    }
}
