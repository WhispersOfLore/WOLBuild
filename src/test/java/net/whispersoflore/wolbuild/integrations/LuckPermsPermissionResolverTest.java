package net.whispersoflore.wolbuild.integrations;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedDataManager;
import net.luckperms.api.cacheddata.CachedPermissionData;
import net.luckperms.api.model.user.User;
import net.luckperms.api.model.user.UserManager;
import net.luckperms.api.util.Tristate;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class LuckPermsPermissionResolverTest {

    @Test
    void checkPermissionResolvesThroughTheLuckPermsApi() {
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
            LuckPermsPermissionResolver resolver = LuckPermsPermissionResolver.connect();

            assertEquals(Optional.of(true), resolver.checkPermission(actor, "wolbuild.use"));
            assertEquals(Optional.of("builder"), resolver.primaryGroup(actor));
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
            LuckPermsPermissionResolver resolver = LuckPermsPermissionResolver.connect();

            assertTrue(resolver.checkPermission(actor, "wolbuild.use").isEmpty());
            assertTrue(resolver.primaryGroup(actor).isEmpty());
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
            LuckPermsPermissionResolver resolver = LuckPermsPermissionResolver.connect();

            assertTrue(resolver.checkPermission(actor, "wolbuild.use").isEmpty());
        }
    }
}
