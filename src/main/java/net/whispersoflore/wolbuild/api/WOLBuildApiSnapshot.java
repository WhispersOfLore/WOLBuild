package net.whispersoflore.wolbuild.api;

import net.whispersoflore.wolbuild.api.integration.IntegrationService;

/**
 * Immutable {@link WOLBuildApi} implementation installed by the plugin
 * bootstrap on enable and cleared on disable.
 */
public record WOLBuildApiSnapshot(IntegrationService integrations) implements WOLBuildApi {

    @Override
    public String apiVersion() {
        return API_VERSION;
    }
}
