package net.whispersoflore.wolbuild.integrations;

import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

/**
 * Required primary integration (docs/DEPENDENCIES.md, docs/references/WorldEdit.md).
 * Detection only in the foundation phase -- WOLBuild does not call into the
 * WorldEdit API yet, it only confirms the provider is installed and enabled
 * so later phases can safely refuse to enable operational modules without it.
 */
public final class WorldEditHook implements IntegrationHook {

    static final String ID = "worldedit";
    static final String DISPLAY_NAME = "WorldEdit";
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
