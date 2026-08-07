package net.whispersoflore.wolbuild.api.schematic;

/**
 * Outcome of {@code SchematicService#load}. Carries the prepared
 * {@link SchematicPlacement} on success -- never a placed structure, since
 * loading only ever produces a plan awaiting confirmation.
 */
public record LoadSchematicResult(boolean success, String reasonCode, String message, SchematicPlacement placement) {

    public static LoadSchematicResult success(SchematicPlacement placement) {
        return new LoadSchematicResult(true, "placement-prepared", null, placement);
    }

    public static LoadSchematicResult failure(String reasonCode, String message) {
        return new LoadSchematicResult(false, reasonCode, message, null);
    }
}
