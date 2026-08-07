package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.catalog.FavoriteRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * {@link FavoritesRepository} backed by the {@code favorites} table.
 * {@code (player_id, resource_type, resource_id)} is the natural key --
 * adding an already-favorited resource is a no-op, not a duplicate row.
 */
public final class SqliteFavoritesRepository implements FavoritesRepository {

    public static final Migration MIGRATION = new CreateFavoritesTable();

    private final DatabaseProvider database;

    public SqliteFavoritesRepository(DatabaseProvider database) {
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> add(FavoriteRecord record) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT OR IGNORE INTO favorites (player_id, resource_type, resource_id, created_at) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, record.playerId().toString());
                ps.setString(2, record.resourceType());
                ps.setString(3, record.resourceId().toString());
                ps.setLong(4, record.createdAt().toEpochMilli());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Void> remove(UUID playerId, String resourceType, UUID resourceId) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM favorites WHERE player_id = ? AND resource_type = ? AND resource_id = ?")) {
                ps.setString(1, playerId.toString());
                ps.setString(2, resourceType);
                ps.setString(3, resourceId.toString());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<List<FavoriteRecord>> list(UUID playerId) {
        return database.execute(connection -> {
            List<FavoriteRecord> results = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM favorites WHERE player_id = ? ORDER BY created_at DESC")) {
                ps.setString(1, playerId.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(new FavoriteRecord(
                                UUID.fromString(rs.getString("player_id")),
                                rs.getString("resource_type"),
                                UUID.fromString(rs.getString("resource_id")),
                                Instant.ofEpochMilli(rs.getLong("created_at"))));
                    }
                }
            }
            return results;
        });
    }

    private static final class CreateFavoritesTable implements Migration {
        @Override
        public int version() {
            return 4;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE favorites (
                            player_id TEXT NOT NULL,
                            resource_type TEXT NOT NULL,
                            resource_id TEXT NOT NULL,
                            created_at INTEGER NOT NULL,
                            PRIMARY KEY (player_id, resource_type, resource_id)
                        )
                        """);
            }
        }
    }
}
