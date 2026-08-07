package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.wego.MappingAuthorityMode;
import net.whispersoflore.wolbuild.api.wego.WeGoMapping;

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
 * {@link WeGoMappingRepository} backed by the {@code wego_mappings} table.
 * {@code UNIQUE(external_type, external_id)} enforces that an external
 * identity maps to at most one local resource at a time -- redefining it
 * requires an explicit remove first ({@link net.whispersoflore.wolbuild.wego.WeGoMappingManager#define}),
 * not a silent overwrite, matching "explicit mapping configuration" rather
 * than implicit sync.
 */
public final class SqliteWeGoMappingRepository implements WeGoMappingRepository {

    public static final Migration MIGRATION = new CreateWeGoMappingsTable();

    private final DatabaseProvider database;

    public SqliteWeGoMappingRepository(DatabaseProvider database) {
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> save(WeGoMapping mapping) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO wego_mappings
                        (id, external_type, external_id, local_type, local_id, authority_mode, created_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """)) {
                ps.setString(1, mapping.id().toString());
                ps.setString(2, mapping.externalType());
                ps.setString(3, mapping.externalId());
                ps.setString(4, mapping.localType());
                ps.setString(5, mapping.localId().toString());
                ps.setString(6, mapping.authorityMode().name());
                ps.setLong(7, mapping.createdAt().toEpochMilli());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Void> remove(UUID id) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM wego_mappings WHERE id = ?")) {
                ps.setString(1, id.toString());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Optional<WeGoMapping>> findByExternal(String externalType, String externalId) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM wego_mappings WHERE external_type = ? AND external_id = ?")) {
                ps.setString(1, externalType);
                ps.setString(2, externalId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(toMapping(rs)) : Optional.<WeGoMapping>empty();
                }
            }
        });
    }

    @Override
    public CompletableFuture<List<WeGoMapping>> list() {
        return database.execute(connection -> {
            List<WeGoMapping> results = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM wego_mappings ORDER BY created_at DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(toMapping(rs));
                }
            }
            return results;
        });
    }

    private static WeGoMapping toMapping(ResultSet rs) throws SQLException {
        return new WeGoMapping(
                UUID.fromString(rs.getString("id")),
                rs.getString("external_type"),
                rs.getString("external_id"),
                rs.getString("local_type"),
                UUID.fromString(rs.getString("local_id")),
                MappingAuthorityMode.valueOf(rs.getString("authority_mode")),
                Instant.ofEpochMilli(rs.getLong("created_at")));
    }

    private static final class CreateWeGoMappingsTable implements Migration {
        @Override
        public int version() {
            return 9;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE wego_mappings (
                            id TEXT PRIMARY KEY,
                            external_type TEXT NOT NULL,
                            external_id TEXT NOT NULL,
                            local_type TEXT NOT NULL,
                            local_id TEXT NOT NULL,
                            authority_mode TEXT NOT NULL,
                            created_at INTEGER NOT NULL,
                            UNIQUE (external_type, external_id)
                        )
                        """);
            }
        }
    }
}
