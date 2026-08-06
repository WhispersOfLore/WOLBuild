package net.whispersoflore.wolbuild.api;

import net.whispersoflore.wolbuild.api.integration.IntegrationService;

/**
 * The public, versioned WOLBuild API entry point (docs/api/Public-API.md).
 * This is the only supported integration boundary for external plugins and
 * future WOLBuild modules alike -- internal managers are not API and must
 * never be exposed through this interface.
 * <p>
 * Additional services (BuilderService, ProjectService, AssetService,
 * SchematicService, PreviewService) are added by the phases that implement
 * those modules; the foundation phase only publishes capability discovery.
 */
public interface WOLBuildApi {

    /**
     * Semantic version of this API contract, independent of the plugin's
     * own release version (docs/api/Public-API.md "Compatibility").
     */
    String API_VERSION = "1.0.0";

    String apiVersion();

    IntegrationService integrations();
}
