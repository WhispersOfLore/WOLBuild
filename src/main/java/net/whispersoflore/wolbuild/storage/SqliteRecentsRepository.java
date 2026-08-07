package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.catalog.RecentEntry;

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
 * {@link RecentsRepository} backed by the {@code recents} table.
 * {@code (player_id, resource_type, resource_id)} is the natural key --
 * re-using a resource updates its {@code last_used_at} in place rather
 * than growing an unbounded history.
 */
public final class SqliteRecentsRepository implements RecentsRepository {

    public static final Migration MIGRATION = new CreateRecentsTable();

    private final DatabaseProvider database;

    public SqliteRecentsRepository(DatabaseProvider database) {
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> recordUse(RecentEntry entry) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO recents (player_id, resource_type, resource_id, last_used_at)
                    VALUES (?, ?, ?, ?)
                    ON CONFLICT(player_id, resource_type, resource_id)
                    DO UPDATE SET last_used_at = excluded.last_used_at
                    """)) {
                ps.setString(1, entry.playerId().toString());
                ps.setString(2, entry.resourceType());
                ps.setString(3, entry.resourceId().toString());
                ps.setLong(4, entry.lastUsedAt().toEpochMilli());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<List<RecentEntry>> list(UUID playerId, int limit) {
        return database.execute(connection -> {
            List<RecentEntry> results = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM recents WHERE player_id = ? ORDER BY last_used_at DESC LIMIT ?")) {
                ps.setString(1, playerId.toString());
                ps.setInt(2, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(new RecentEntry(
                                UUID.fromString(rs.getString("player_id")),
                                rs.getString("resource_type"),
                                UUID.fromString(rs.getString("resource_id")),
                                Instant.ofEpochMilli(rs.getLong("last_used_at"))));
                    }
                }
            }
            return results;
        });
    }

    @Override
    public CompletableFuture<Void> clear(UUID playerId) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM recents WHERE player_id = ?")) {
                ps.setString(1, playerId.toString());
                ps.executeUpdate();
            }
            return null;
        });
    }

    private static final class CreateRecentsTable implements Migration {
        @Override
        public int version() {
            return 5;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE recents (
                            player_id TEXT NOT NULL,
                            resource_type TEXT NOT NULL,
                            resource_id TEXT NOT NULL,
                            last_used_at INTEGER NOT NULL,
                            PRIMARY KEY (player_id, resource_type, resource_id)
                        )
                        """);
            }
        }
    }
}
