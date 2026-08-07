package net.whispersoflore.wolbuild.api.schematic;

/**
 * Outcome of {@code SchematicService#save}, matching the typed-decision
 * pattern used by {@code BuilderResult}/{@code AuthorizationDecision}
 * elsewhere. Carries the created {@link SchematicRecord} on success.
 */
public record SaveSchematicResult(boolean success, String reasonCode, String message, SchematicRecord record) {

    public static SaveSchematicResult success(SchematicRecord record) {
        return new SaveSchematicResult(true, "schematic-saved", null, record);
    }

    public static SaveSchematicResult failure(String reasonCode, String message) {
        return new SaveSchematicResult(false, reasonCode, message, null);
    }
}
