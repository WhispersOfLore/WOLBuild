package net.whispersoflore.wolbuild.api.asset;

/**
 * Mirrors {@code api.schematic.SchematicScope} -- kept as a separate type
 * rather than a shared one so each catalog's scope can evolve
 * independently without a cross-package coupling between Schematic and
 * Asset. {@code PROJECT} added in Phase 8 now that Projects exist -- a
 * {@code PROJECT}-scoped record's {@link AssetRecord#projectId()} is the
 * project it belongs to.
 */
public enum AssetScope {
    PERSONAL,
    PROJECT,
    SERVER
}
