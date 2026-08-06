package net.whispersoflore.wolbuild.storage;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Unit of work executed against the storage connection off the calling
 * thread (ADR-008: "storage work is asynchronous; results cross a
 * scheduler boundary before Paper interaction").
 */
@FunctionalInterface
public interface SqlWork<T> {

    T run(Connection connection) throws SQLException;
}
