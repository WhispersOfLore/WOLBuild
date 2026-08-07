package net.whispersoflore.wolbuild.api.builder;

import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

/**
 * WOLBuild's sole entry point onto the builder workflow (docs/features/Builder-Mode.md).
 * The GUI, commands, and every future consumer call this instead of
 * touching WorldEdit or LuckPerms directly -- Builder Engine owns the
 * session/operation orchestration; presentation code only reads
 * {@link BuilderSession} snapshots and submits requests.
 * <p>
 * Registered in the service registry only while both {@code WorldEditService}
 * and {@code AuthorizationService} are healthy -- see {@code BuilderModule}.
 * Every method must be called from the same thread {@code WorldEditService}
 * requires (Paper's main thread).
 */
public interface BuilderService {

    Optional<BuilderSession> activeSession(UUID actorId);

    /** Starts a session for {@code actor}, checking {@code wolbuild.builder.mode} first. */
    BuilderResult startSession(Player actor);

    BuilderResult endSession(UUID actorId, BuilderSessionEndReason reason);

    /** Validates permission, dispatches to WorldEditService, and updates session state. */
    BuilderResult submitOperation(Player actor, BuilderOperationRequest request);
}
