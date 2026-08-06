package net.whispersoflore.wolbuild.integrations;

import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;

/**
 * A single provider adapter (docs/api/Plugin-Hooks.md). A hook only
 * detects presence, version, and health through Bukkit's own
 * {@code PluginManager} -- it must not import the provider's own API
 * classes just to answer "is it here and healthy", so probing never risks
 * a {@code NoClassDefFoundError} when the provider is absent. Deeper API
 * usage belongs to the phase that actually implements the capability
 * (Phase 2 permissions, Phase 3 WorldEdit).
 */
public interface IntegrationHook {

    String id();

    String displayName();

    /** True for WorldEdit and LuckPerms; false for every optional adapter. */
    boolean required();

    IntegrationStatus probe(Server server);
}
