package net.whispersoflore.wolbuild.builder;

import net.whispersoflore.wolbuild.api.builder.BuilderSession;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure in-memory session registry -- one active session per actor. No
 * permission, WorldEdit, or event concerns here; {@link BuilderEngine}
 * composes this with those. A session's mere presence in this map is its
 * INACTIVE-vs-active distinction (docs/features/Builder-Mode.md); there is
 * no separate stored INACTIVE entry.
 */
public final class BuilderSessionManager {

    private final Map<UUID, BuilderSession> sessions = new ConcurrentHashMap<>();

    public Optional<BuilderSession> get(UUID actorId) {
        return Optional.ofNullable(sessions.get(actorId));
    }

    public boolean isActive(UUID actorId) {
        return sessions.containsKey(actorId);
    }

    public BuilderSession start(UUID actorId) {
        BuilderSession session = BuilderSession.start(actorId);
        sessions.put(actorId, session);
        return session;
    }

    public Optional<BuilderSession> remove(UUID actorId) {
        return Optional.ofNullable(sessions.remove(actorId));
    }

    /** Replaces the stored session, only if one is already present for this actor. */
    public void replace(UUID actorId, BuilderSession updated) {
        sessions.computeIfPresent(actorId, (id, existing) -> updated);
    }

    public Collection<BuilderSession> all() {
        return List.copyOf(sessions.values());
    }

    public void clear() {
        sessions.clear();
    }
}
