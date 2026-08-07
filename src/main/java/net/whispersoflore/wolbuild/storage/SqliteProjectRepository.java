package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.project.ProjectMembership;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectRole;
import net.whispersoflore.wolbuild.api.project.ProjectStatus;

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
 * {@link ProjectRepository} backed by the {@code projects} and
 * {@code project_members} tables (a normalized membership table, not
 * roles embedded on the project row -- one project has many members).
 */
public final class SqliteProjectRepository implements ProjectRepository {

    public static final Migration MIGRATION = new CreateProjectTables();

    private final DatabaseProvider database;

    public SqliteProjectRepository(DatabaseProvider database) {
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> save(ProjectRecord record) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO projects (id, name, owner, status, created_at) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, record.id().toString());
                ps.setString(2, record.name());
                ps.setString(3, record.owner().toString());
                ps.setString(4, record.status().name());
                ps.setLong(5, record.createdAt().toEpochMilli());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Optional<ProjectRecord>> find(UUID id) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM projects WHERE id = ?")) {
                ps.setString(1, id.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(toRecord(rs)) : Optional.<ProjectRecord>empty();
                }
            }
        });
    }

    @Override
    public CompletableFuture<List<ProjectRecord>> listForMember(UUID playerId) {
        return database.execute(connection -> {
            List<ProjectRecord> results = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement("""
                    SELECT p.* FROM projects p
                    JOIN project_members m ON p.id = m.project_id
                    WHERE m.player_id = ?
                    ORDER BY p.created_at DESC
                    """)) {
                ps.setString(1, playerId.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(toRecord(rs));
                    }
                }
            }
            return results;
        });
    }

    @Override
    public CompletableFuture<List<ProjectMembership>> listMembers(UUID projectId) {
        return database.execute(connection -> {
            List<ProjectMembership> results = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM project_members WHERE project_id = ? ORDER BY joined_at ASC")) {
                ps.setString(1, projectId.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(new ProjectMembership(
                                UUID.fromString(rs.getString("project_id")),
                                UUID.fromString(rs.getString("player_id")),
                                ProjectRole.valueOf(rs.getString("role")),
                                Instant.ofEpochMilli(rs.getLong("joined_at"))));
                    }
                }
            }
            return results;
        });
    }

    @Override
    public CompletableFuture<Optional<ProjectRole>> roleOf(UUID projectId, UUID playerId) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT role FROM project_members WHERE project_id = ? AND player_id = ?")) {
                ps.setString(1, projectId.toString());
                ps.setString(2, playerId.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(ProjectRole.valueOf(rs.getString("role"))) : Optional.<ProjectRole>empty();
                }
            }
        });
    }

    @Override
    public CompletableFuture<Void> addMember(ProjectMembership membership) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO project_members (project_id, player_id, role, joined_at)
                    VALUES (?, ?, ?, ?)
                    ON CONFLICT(project_id, player_id)
                    DO UPDATE SET role = excluded.role
                    """)) {
                ps.setString(1, membership.projectId().toString());
                ps.setString(2, membership.playerId().toString());
                ps.setString(3, membership.role().name());
                ps.setLong(4, membership.joinedAt().toEpochMilli());
                ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public CompletableFuture<Void> removeMember(UUID projectId, UUID playerId) {
        return database.execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM project_members WHERE project_id = ? AND player_id = ?")) {
                ps.setString(1, projectId.toString());
                ps.setString(2, playerId.toString());
                ps.executeUpdate();
            }
            return null;
        });
    }

    private static ProjectRecord toRecord(ResultSet rs) throws SQLException {
        return new ProjectRecord(
                UUID.fromString(rs.getString("id")),
                rs.getString("name"),
                UUID.fromString(rs.getString("owner")),
                ProjectStatus.valueOf(rs.getString("status")),
                Instant.ofEpochMilli(rs.getLong("created_at")));
    }

    private static final class CreateProjectTables implements Migration {
        @Override
        public int version() {
            return 6;
        }

        @Override
        public void apply(Connection connection) throws SQLException {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE projects (
                            id TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            owner TEXT NOT NULL,
                            status TEXT NOT NULL,
                            created_at INTEGER NOT NULL
                        )
                        """);
                statement.execute("""
                        CREATE TABLE project_members (
                            project_id TEXT NOT NULL,
                            player_id TEXT NOT NULL,
                            role TEXT NOT NULL,
                            joined_at INTEGER NOT NULL,
                            PRIMARY KEY (project_id, player_id)
                        )
                        """);
            }
        }
    }
}
