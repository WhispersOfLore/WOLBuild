package net.whispersoflore.wolbuild.api.schematic;

/**
 * docs/features/Schematic-Library.md: "owner, project/global scope."
 * {@code PROJECT} added in Phase 8 now that Projects exist -- a
 * {@code PROJECT}-scoped record's {@link SchematicRecord#projectId()} is
 * the project it belongs to.
 */
public enum SchematicScope {
    PERSONAL,
    PROJECT,
    SERVER
}
