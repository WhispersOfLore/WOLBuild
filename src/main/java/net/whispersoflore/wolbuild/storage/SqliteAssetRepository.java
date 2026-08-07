package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.asset.AssetQuery;
import net.whispersoflore.wolbuild.api.asset.AssetRecord;
import net.whispersoflore.wolbuild.api.asset.AssetScope;
import net.whispersoflore.wolbuild.api.catalog.Page;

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
 * {@link AssetRepository} backed by the {@code assets} metadata table --
 * no payload file, unlike {@code SqliteSchematicRepository}: an asset's
 * payload, if any, is a referenced schematic (ADR-004: "assets may
 * reference schematics but are not schematics").
 */
public final class SqliteAssetRepository implements AssetRepository {

    public static final Migration MIGRATION = new CreateAssetsTable();
    /** Phase 8: adds {@code project_id} once Projects exist. Never edit {@link #MIGRATION} after release -- always add a new migration. */
    public static final Migration ADD_PROJECT_ID_MIGRATION = new AddProjectIdColumn();

    private final DatabaseProvider database;

    public SqliteAssetRepository(DatabaseProvider database) {
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> save(AssetRecord record) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO assets (id, name, type, owner, scope, project_id, tags, linked_schematic_id, revision, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, record.id().toString());
                ps.setString(2, record.name());
                ps.setString(3, record.type());
                ps.setString(4, record.owner().toString());
                ps.setString(5, record.scope().name());
                ps.setString(6, record.projectId() != null ? record.projectId().toString() : null);
                ps.setString(7, String.join(",", record.tags()));
                ps.setString(8, record.linkedSchematicId() != null ? record.linkedSchematicId().toString() : null);
                ps.setInt(9, record.revision());
                ps.setLong(10, record.createdAt().toEpochMilli());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Optional<AssetRecord>> find(UUID id) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM assets WHERE id = ?")) {
                ps.setString(1, id.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(toRecord(rs)) : Optional.<AssetRecord>empty();
                }
            }
        });
    }

    @Override
    public CompletableFuture<Page<AssetRecord>> search(AssetQuery query, int page, int pageSize) {
        return database.execute(connection -> {
            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();

            if (query.type() != null) {
                where.append(" AND type = ?");
                params.add(query.type());
            }
            if (query.scope() != null) {
                where.append(" AND scope = ?");
                params.add(query.scope().name());
            }
            if (query.owner() != null) {
                where.append(" AND owner = ?");
                params.add(query.owner().toString());
            }
            if (query.projectId() != null) {
                where.append(" AND project_id = ?");
                params.add(query.projectId().toString());
            }
            for (String tag : query.tags()) {
                where.append(" AND (',' || tags || ',') LIKE ?");
                params.add("%," + tag + ",%");
            }

            long total = count(connection, where.toString(), params);

            List<AssetRecord> results = new ArrayList<>();
            String sql = "SELECT * FROM assets" + where + " ORDER BY created_at DESC LIMIT ? OFFSET ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int index = bindParams(ps, params);
                ps.setInt(index++, pageSize);
                ps.setInt(index, page * pageSize);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(toRecord(rs));
                    }
                }
            }
            return new Page<>(results, page, pageSize, total);
        });
    }

    private static long count(Connection connection, String where, List<Object> params) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM assets" + where)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }
        return index;
    }

    private static AssetRecord toRecord(ResultSet rs) throws SQLException {
        String tagsRaw = rs.getString("tags");
        List<String> tags = tagsRaw == null || tagsRaw.isBlank() ? List.of() : List.of(tagsRaw.split(","));
        String linkedId = rs.getString("linked_schematic_id");
        String projectIdRaw = rs.getString("project_id");
        return new AssetRecord(
                UUID.fromString(rs.getString("id")),
                rs.getString("name"),
                rs.getString("type"),
                UUID.fromString(rs.getString("owner")),
                AssetScope.valueOf(rs.getString("scope")),
                projectIdRaw != null ? UUID.fromString(projectIdRaw) : null,
                tags,
                linkedId != null ? UUID.fromString(linkedId) : null,
                rs.getInt("revision"),
                Instant.ofEpochMilli(rs.getLong("created_at")));
    }

    private static final class CreateAssetsTable implements Migration {
        @Override
        public int version() {
            return 3;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE assets (
                            id TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            type TEXT NOT NULL,
                            owner TEXT NOT NULL,
                            scope TEXT NOT NULL,
                            tags TEXT,
                            linked_schematic_id TEXT,
                            revision INTEGER NOT NULL,
                            created_at INTEGER NOT NULL
                        )
                        """);
            }
        }
    }

    private static final class AddProjectIdColumn implements Migration {
        @Override
        public int version() {
            return 8;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("ALTER TABLE assets ADD COLUMN project_id TEXT");
            }
        }
    }
}
