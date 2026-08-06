package net.whispersoflore.wolbuild.api.integration;

/**
 * Capability state of an integration adapter, per docs/api/Plugin-Hooks.md.
 */
public enum IntegrationHealth {
    AVAILABLE,
    DEGRADED,
    UNAVAILABLE
}
