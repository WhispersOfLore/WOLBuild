package net.whispersoflore.wolbuild.api.integration;

/**
 * Immutable, sanitized snapshot of one integration adapter's state. Never
 * carries a live provider object -- only opaque identifiers and display
 * data, per docs/api/Plugin-Hooks.md ("Provider objects remain inside the
 * adapter and are never persisted or returned by public services").
 *
 * @param id              stable lowercase identifier, e.g. "worldedit"
 * @param displayName     human-readable provider name, e.g. "WorldEdit"
 * @param required        true for WorldEdit/LuckPerms; false for every optional adapter
 * @param health          current capability state
 * @param detectedVersion provider-reported version, or null when unavailable
 * @param message         short human-readable explanation, or null when healthy
 */
public record IntegrationStatus(
        String id,
        String displayName,
        boolean required,
        IntegrationHealth health,
        String detectedVersion,
        String message
) {
    public static IntegrationStatus available(String id, String displayName, boolean required, String detectedVersion) {
        return new IntegrationStatus(id, displayName, required, IntegrationHealth.AVAILABLE, detectedVersion, null);
    }

    public static IntegrationStatus degraded(String id, String displayName, boolean required, String detectedVersion, String message) {
        return new IntegrationStatus(id, displayName, required, IntegrationHealth.DEGRADED, detectedVersion, message);
    }

    public static IntegrationStatus unavailable(String id, String displayName, boolean required, String message) {
        return new IntegrationStatus(id, displayName, required, IntegrationHealth.UNAVAILABLE, null, message);
    }
}
