package net.whispersoflore.wolbuild.integrations;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.util.Tristate;
import net.whispersoflore.wolbuild.api.authorization.PermissionResolver;
import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

import java.util.Optional;
import java.util.UUID;

/**
 * Required primary integration (docs/DEPENDENCIES.md). {@link #probe} only
 * detects presence through Bukkit's {@code PluginManager}, never touching
 * LuckPerms's own classes, so it stays safe when LuckPerms is absent
 * (see {@link IntegrationHook}). {@link #connect()} and the
 * {@link PermissionResolver} methods below are the Phase 2 addition --
 * WOLBuild now resolves permissions/groups through the real LuckPerms API,
 * not just presence. Callers must only invoke {@link #connect()} after a
 * probe has reported LuckPerms {@code AVAILABLE}.
 */
public final class LuckPermsHook implements IntegrationHook, PermissionResolver {

    public static final String ID = "luckperms";
    public static final String DISPLAY_NAME = "LuckPerms";
    static final String PLUGIN_NAME = "LuckPerms";

    private volatile LuckPerms api;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String displayName() {
        return DISPLAY_NAME;
    }

    @Override
    public boolean required() {
        return true;
    }

    @Override
    public IntegrationStatus probe(Server server) {
        Plugin plugin = server.getPluginManager().getPlugin(PLUGIN_NAME);
        if (plugin == null) {
            return IntegrationStatus.unavailable(ID, DISPLAY_NAME, true,
                    "LuckPerms is not installed. Operational modules will not enable.");
        }
        if (!plugin.isEnabled()) {
            return IntegrationStatus.unavailable(ID, DISPLAY_NAME, true,
                    "LuckPerms is installed but not enabled.");
        }
        return IntegrationStatus.available(ID, DISPLAY_NAME, true, plugin.getPluginMeta().getVersion());
    }

    /** Binds to the live LuckPerms API. Only call once {@link #probe} reports AVAILABLE. */
    public void connect() {
        this.api = LuckPermsProvider.get();
    }

    public boolean isConnected() {
        return api != null;
    }

    @Override
    public Optional<Boolean> checkPermission(UUID actorId, String node) {
        LuckPerms lp = api;
        if (lp == null) {
            return Optional.empty();
        }
        User user = lp.getUserManager().getUser(actorId);
        if (user == null) {
            return Optional.empty();
        }
        Tristate result = user.getCachedData().getPermissionData().checkPermission(node);
        return result == Tristate.UNDEFINED ? Optional.empty() : Optional.of(result.asBoolean());
    }

    /** The actor's LuckPerms primary group, or empty when unresolvable. */
    public Optional<String> primaryGroup(UUID actorId) {
        LuckPerms lp = api;
        if (lp == null) {
            return Optional.empty();
        }
        User user = lp.getUserManager().getUser(actorId);
        return user == null ? Optional.empty() : Optional.of(user.getPrimaryGroup());
    }
}
