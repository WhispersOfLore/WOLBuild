package net.whispersoflore.wolbuild.storage;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * A single, versioned schema change (ADR-008: "schemas and migrations are
 * versioned"). Applied at most once, in ascending {@link #version()} order,
 * tracked in the {@code schema_version} table.
 */
public interface Migration {

    /** Target schema version this migration produces. Must be unique and ascending. */
    int version();

    void apply(Connection connection) throws SQLException;
}
