package net.whispersoflore.wolbuild.api.authorization;

import java.util.Optional;
import java.util.UUID;

/**
 * Resolves a single permission node for an actor. LuckPerms is the sole
 * permission/group authority (docs/PERMISSIONS.md); WOLBuild never
 * reimplements group resolution itself, only queries this contract.
 */
public interface PermissionResolver {

    /**
     * @return {@code true}/{@code false} when resolvable, empty when the
     * actor cannot currently be resolved (not loaded, resolver not
     * connected). Callers must treat empty as "cannot verify" and fail
     * closed -- never as an implicit allow.
     */
    Optional<Boolean> checkPermission(UUID actorId, String node);
}
