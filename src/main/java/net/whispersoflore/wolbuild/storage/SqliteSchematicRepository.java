package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.schematic.SchematicDimensions;
import net.whispersoflore.wolbuild.api.schematic.SchematicRecord;
import net.whispersoflore.wolbuild.api.schematic.SchematicScope;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * {@link SchematicRepository} backed by the {@code schematics} metadata
 * table plus one payload file per schematic (never inline in the database
 * -- docs/ARCHITECTURE_REVIEW.md). Both the payload write and the metadata
 * insert run inside the same {@link DatabaseProvider#execute} call, so
 * they're sequenced on the same single storage thread as every other
 * database operation -- no separate executor needed, and a payload write
 * always completes before its metadata row is inserted.
 */
public final class SqliteSchematicRepository implements SchematicRepository {

    public static final Migration MIGRATION = new CreateSchematicsTable();
    /** Phase 8: adds {@code project_id} once Projects exist. Never edit {@link #MIGRATION} after release -- always add a new migration. */
    public static final Migration ADD_PROJECT_ID_MIGRATION = new AddProjectIdColumn();

    private final DatabaseProvider database;
    private final Path payloadDirectory;

    public SqliteSchematicRepository(DatabaseProvider database, File payloadDirectory) {
        this.database = database;
        this.payloadDirectory = payloadDirectory.toPath();
    }

    @Override
    public CompletableFuture<Void> save(SchematicRecord record, byte[] payload) {
        return database.execute(connection -> {
            writePayload(record.id(), payload);
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO schematics (id, name, owner, scope, project_id, tags, width, height, length, checksum, version, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, record.id().toString());
                ps.setString(2, record.name());
                ps.setString(3, record.owner().toString());
                ps.setString(4, record.scope().name());
                ps.setString(5, record.projectId() != null ? record.projectId().toString() : null);
                ps.setString(6, String.join(",", record.tags()));
                ps.setInt(7, record.dimensions().width());
                ps.setInt(8, record.dimensions().height());
                ps.setInt(9, record.dimensions().length());
                ps.setString(10, record.checksum());
                ps.setInt(11, record.version());
                ps.setLong(12, record.createdAt().toEpochMilli());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Optional<SchematicRecord>> find(UUID id) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM schematics WHERE id = ?")) {
                ps.setString(1, id.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(toRecord(rs)) : Optional.<SchematicRecord>empty();
                }
            }
        });
    }

    @Override
    public CompletableFuture<Optional<byte[]>> loadPayload(UUID id) {
        return database.execute(connection -> readPayload(id));
    }

    @Override
    public CompletableFuture<List<SchematicRecord>> listByOwner(UUID owner) {
        return database.execute(connection -> {
            List<SchematicRecord> results = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM schematics WHERE owner = ? ORDER BY created_at DESC")) {
                ps.setString(1, owner.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(toRecord(rs));
                    }
                }
            }
            return results;
        });
    }

    private void writePayload(UUID id, byte[] payload) {
        try {
            Path path = payloadPath(id);
            Files.createDirectories(path.getParent());
            Files.write(path, payload);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Optional<byte[]> readPayload(UUID id) {
        try {
            Path path = payloadPath(id);
            if (!Files.exists(path)) {
                return Optional.empty();
            }
            return Optional.of(Files.readAllBytes(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path payloadPath(UUID id) {
        return payloadDirectory.resolve(id + ".schem");
    }

    private static SchematicRecord toRecord(ResultSet rs) throws SQLException {
        String tagsRaw = rs.getString("tags");
        List<String> tags = tagsRaw == null || tagsRaw.isBlank() ? List.of() : List.of(tagsRaw.split(","));
        String projectIdRaw = rs.getString("project_id");
        return new SchematicRecord(
                UUID.fromString(rs.getString("id")),
                rs.getString("name"),
                UUID.fromString(rs.getString("owner")),
                SchematicScope.valueOf(rs.getString("scope")),
                projectIdRaw != null ? UUID.fromString(projectIdRaw) : null,
                tags,
                new SchematicDimensions(rs.getInt("width"), rs.getInt("height"), rs.getInt("length")),
                rs.getString("checksum"),
                rs.getInt("version"),
                Instant.ofEpochMilli(rs.getLong("created_at")));
    }

    private static final class CreateSchematicsTable implements Migration {
        @Override
        public int version() {
            return 2;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE schematics (
                            id TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            owner TEXT NOT NULL,
                            scope TEXT NOT NULL,
                            tags TEXT,
                            width INTEGER NOT NULL,
                            height INTEGER NOT NULL,
                            length INTEGER NOT NULL,
                            checksum TEXT NOT NULL,
                            version INTEGER NOT NULL,
                            created_at INTEGER NOT NULL
                        )
                        """);
            }
        }
    }

    private static final class AddProjectIdColumn implements Migration {
        @Override
        public int version() {
            return 7;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("ALTER TABLE schematics ADD COLUMN project_id TEXT");
            }
        }
    }
}
