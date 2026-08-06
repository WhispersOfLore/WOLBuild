package net.whispersoflore.wolbuild.storage;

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
 * {@link AuditRepository} backed by the {@code audit_log} table. Its
 * migration is exposed as a static constant so the bootstrap can register it
 * with the {@link DatabaseProvider} alongside every other module's
 * migrations, in one ascending-version sequence.
 */
public final class SqliteAuditRepository implements AuditRepository {

    public static final Migration MIGRATION = new CreateAuditLogTable();

    private final DatabaseProvider database;

    public SqliteAuditRepository(DatabaseProvider database) {
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> record(AuditRecord record) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO audit_log (timestamp, actor_id, action, allowed, reason) VALUES (?, ?, ?, ?, ?)")) {
                ps.setLong(1, record.timestamp().toEpochMilli());
                ps.setString(2, record.actorId() != null ? record.actorId().toString() : null);
                ps.setString(3, record.action());
                ps.setInt(4, record.allowed() ? 1 : 0);
                ps.setString(5, record.reason());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<List<AuditRecord>> recent(int limit) {
        return database.execute(connection -> {
            List<AuditRecord> results = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT id, timestamp, actor_id, action, allowed, reason FROM audit_log ORDER BY id DESC LIMIT ?")) {
                ps.setInt(1, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String actorIdText = rs.getString("actor_id");
                        results.add(new AuditRecord(
                                rs.getLong("id"),
                                Instant.ofEpochMilli(rs.getLong("timestamp")),
                                actorIdText != null ? UUID.fromString(actorIdText) : null,
                                rs.getString("action"),
                                rs.getInt("allowed") == 1,
                                rs.getString("reason")));
                    }
                }
            }
            return results;
        });
    }

    private static final class CreateAuditLogTable implements Migration {
        @Override
        public int version() {
            return 1;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE audit_log (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            timestamp INTEGER NOT NULL,
                            actor_id TEXT,
                            action TEXT NOT NULL,
                            allowed INTEGER NOT NULL,
                            reason TEXT
                        )
                        """);
            }
        }
    }
}
