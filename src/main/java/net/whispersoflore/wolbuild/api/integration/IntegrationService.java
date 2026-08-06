package net.whispersoflore.wolbuild.api.integration;

import java.util.Collection;
import java.util.Optional;

/**
 * Capability and provider health discovery, per docs/api/Public-API.md's
 * service table. This is the only supported way to ask WOLBuild whether an
 * integration is present and healthy; consumers never touch a provider's
 * own classes directly.
 */
public interface IntegrationService {

    /**
     * @return the current status of the named integration ("worldedit",
     * "luckperms", ...), or empty if no adapter with that id is registered.
     */
    Optional<IntegrationStatus> status(String id);

    /**
     * @return a sanitized snapshot of every registered integration adapter.
     */
    Collection<IntegrationStatus> all();

    /**
     * @return true only when every required integration (WorldEdit,
     * LuckPerms) is {@link IntegrationHealth#AVAILABLE}. Later phases gate
     * enabling their operational modules on this.
     */
    boolean requiredIntegrationsHealthy();
}
