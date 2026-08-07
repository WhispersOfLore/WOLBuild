package net.whispersoflore.wolbuild.integrations;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.util.Tristate;
import net.whispersoflore.wolbuild.api.authorization.PermissionResolver;

import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link PermissionResolver} implementation (docs/PERMISSIONS.md:
 * "LuckPerms is the sole permission/group authority"). Deliberately
 * separate from {@link LuckPermsHook}: {@code WOLBuildBootstrap} only
 * constructs this class after {@link LuckPermsHook#probe} already reported
 * LuckPerms {@code AVAILABLE} -- see {@link LuckPermsHook}'s class comment
 * for why that split is required, not stylistic.
 * <p>
 * {@link #connect()} is the only supported construction path -- its
 * signature carries no LuckPerms type, so calling it from
 * {@code WOLBuildBootstrap} doesn't pull any {@code net.luckperms.api}
 * type into {@code WOLBuildBootstrap}'s own bytecode. The
 * {@link LuckPermsProvider#get()} call, and the {@link LuckPerms}-typed
 * value it returns, live entirely inside this class's own compiled method,
 * which is only linked when this class is actually loaded.
 */
public final class LuckPermsPermissionResolver implements PermissionResolver {

    private final LuckPerms api;

    private LuckPermsPermissionResolver(LuckPerms api) {
        this.api = api;
    }

    /** Binds to the live LuckPerms API. Only call once {@code LuckPermsHook.probe} reports AVAILABLE. */
    public static LuckPermsPermissionResolver connect() {
        return new LuckPermsPermissionResolver(LuckPermsProvider.get());
    }

    @Override
    public Optional<Boolean> checkPermission(UUID actorId, String node) {
        User user = api.getUserManager().getUser(actorId);
        if (user == null) {
            return Optional.empty();
        }
        Tristate result = user.getCachedData().getPermissionData().checkPermission(node);
        return result == Tristate.UNDEFINED ? Optional.empty() : Optional.of(result.asBoolean());
    }

    /** The actor's LuckPerms primary group, or empty when unresolvable. */
    public Optional<String> primaryGroup(UUID actorId) {
        User user = api.getUserManager().getUser(actorId);
        return user == null ? Optional.empty() : Optional.of(user.getPrimaryGroup());
    }
}
