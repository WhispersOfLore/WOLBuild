package net.whispersoflore.wolbuild.plugin;

import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import net.whispersoflore.wolbuild.core.ModuleManager;
import net.whispersoflore.wolbuild.storage.DatabaseProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * Formats the startup/health report published at the end of enable and by
 * {@code /wolbuild debug} (docs/COMMANDS.md "Debug Command",
 * docs/ARCHITECTURE_AUDIT.md loading order step 6). Lives in the plugin
 * layer because it composes core (ModuleManager) and api (IntegrationService)
 * output -- Core itself must not depend on either.
 */
public final class Diagnostics {

    private Diagnostics() {
    }

    public static List<String> summary(String pluginName, String pluginVersion,
                                        ModuleManager modules, IntegrationService integrations,
                                        DatabaseProvider database) {
        List<String> lines = new ArrayList<>();
        lines.add(pluginName + " " + pluginVersion);

        lines.add("Modules:");
        if (modules.moduleIds().isEmpty()) {
            lines.add("  (none registered in this phase)");
        } else {
            for (String id : modules.moduleIds()) {
                lines.add("  " + id + ": " + modules.state(id));
            }
        }

        lines.add("Integrations:");
        for (IntegrationStatus status : integrations.all()) {
            String kind = status.required() ? "required" : "optional";
            String version = status.detectedVersion() != null ? " (" + status.detectedVersion() + ")" : "";
            lines.add("  " + status.displayName() + " [" + kind + "]: " + status.health() + version);
        }

        if (database == null || !database.isConnected()) {
            lines.add("Database: not connected");
        } else {
            lines.add("Database: connected (sqlite, schema v" + database.schemaVersion() + ")");
        }
        return lines;
    }
}
