package net.whispersoflore.wolbuild.integrations;

import io.papermc.paper.plugin.configuration.PluginMeta;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedDataManager;
import net.luckperms.api.cacheddata.CachedPermissionData;
import net.luckperms.api.model.user.User;
import net.luckperms.api.model.user.UserManager;
import net.luckperms.api.util.Tristate;
import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LuckPermsHookTest {

    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;

    private final LuckPermsHook hook = new LuckPermsHook();

    @Test
    void unavailableWhenNotInstalled() {
        when(server.getPluginManager()).thenReturn(pluginManager);
        when(pluginManager.getPlugin("LuckPerms")).thenReturn(null);

        assertEquals(IntegrationHealth.UNAVAILABLE, hook.probe(server).health());
    }

    @Test
    void availableWithDetectedVersionWhenEnabled() {
        when(server.getPluginManager()).thenReturn(pluginManager);
        Plugin plugin = mock(Plugin.class);
        PluginMeta meta = mock(PluginMeta.class);
        when(plugin.isEnabled()).thenReturn(true);
        when(plugin.getPluginMeta()).thenReturn(meta);
        when(meta.getVersion()).thenReturn("5.5");
        when(pluginManager.getPlugin("LuckPerms")).thenReturn(plugin);

        IntegrationStatus status = hook.probe(server);

        assertEquals(IntegrationHealth.AVAILABLE, status.health());
        assertEquals("5.5", status.detectedVersion());
    }

    @Test
    void checkPermissionIsEmptyBeforeConnect() {
        assertTrue(hook.checkPermission(UUID.randomUUID(), "wolbuild.use").isEmpty());
        assertFalse(hook.isConnected());
    }

    @Test
    void checkPermissionResolvesThroughTheLuckPermsApiOnceConnected() {
        UUID actor = UUID.randomUUID();
        LuckPerms api = mock(LuckPerms.class);
        UserManager userManager = mock(UserManager.class);
        User user = mock(User.class);
        CachedDataManager cachedData = mock(CachedDataManager.class);
        CachedPermissionData permissionData = mock(CachedPermissionData.class);

        when(api.getUserManager()).thenReturn(userManager);
        when(userManager.getUser(actor)).thenReturn(user);
        when(user.getCachedData()).thenReturn(cachedData);
        when(cachedData.getPermissionData()).thenReturn(permissionData);
        when(permissionData.checkPermission("wolbuild.use")).thenReturn(Tristate.TRUE);
        when(user.getPrimaryGroup()).thenReturn("builder");

        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);
            hook.connect();

            assertTrue(hook.isConnected());
            assertEquals(Optional.of(true), hook.checkPermission(actor, "wolbuild.use"));
            assertEquals(Optional.of("builder"), hook.primaryGroup(actor));
        }
    }

    @Test
    void checkPermissionIsEmptyWhenTheActorIsNotLoaded() {
        UUID actor = UUID.randomUUID();
        LuckPerms api = mock(LuckPerms.class);
        UserManager userManager = mock(UserManager.class);
        when(api.getUserManager()).thenReturn(userManager);
        when(userManager.getUser(actor)).thenReturn(null);

        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);
            hook.connect();

            assertTrue(hook.checkPermission(actor, "wolbuild.use").isEmpty());
            assertTrue(hook.primaryGroup(actor).isEmpty());
        }
    }

    @Test
    void checkPermissionIsEmptyWhenLuckPermsHasNoDefinedAnswer() {
        UUID actor = UUID.randomUUID();
        LuckPerms api = mock(LuckPerms.class);
        UserManager userManager = mock(UserManager.class);
        User user = mock(User.class);
        CachedDataManager cachedData = mock(CachedDataManager.class);
        CachedPermissionData permissionData = mock(CachedPermissionData.class);

        when(api.getUserManager()).thenReturn(userManager);
        when(userManager.getUser(actor)).thenReturn(user);
        when(user.getCachedData()).thenReturn(cachedData);
        when(cachedData.getPermissionData()).thenReturn(permissionData);
        when(permissionData.checkPermission("wolbuild.use")).thenReturn(Tristate.UNDEFINED);

        try (MockedStatic<LuckPermsProvider> provider = mockStatic(LuckPermsProvider.class)) {
            provider.when(LuckPermsProvider::get).thenReturn(api);
            hook.connect();

            assertTrue(hook.checkPermission(actor, "wolbuild.use").isEmpty());
        }
    }
}
