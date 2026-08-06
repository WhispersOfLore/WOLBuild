package net.whispersoflore.wolbuild.integrations;

import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class IntegrationManagerTest {

    private record FakeHook(String id, boolean required, IntegrationStatus result) implements IntegrationHook {
        @Override
        public String displayName() {
            return id;
        }

        @Override
        public IntegrationStatus probe(Server server) {
            return result;
        }
    }

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    @Test
    void requiredIntegrationsHealthyIsTrueOnlyWhenAllRequiredHooksAreAvailable() {
        IntegrationManager manager = new IntegrationManager(logger());
        manager.register(new FakeHook("worldedit", true,
                IntegrationStatus.available("worldedit", "WorldEdit", true, "7.4.4")));
        manager.register(new FakeHook("luckperms", true,
                IntegrationStatus.available("luckperms", "LuckPerms", true, "5.5")));
        manager.register(new FakeHook("placeholderapi", false,
                IntegrationStatus.unavailable("placeholderapi", "PlaceholderAPI", false, "not installed")));

        manager.probeAll(mock(Server.class));

        assertTrue(manager.requiredIntegrationsHealthy());
    }

    @Test
    void requiredIntegrationsHealthyIsFalseWhenARequiredHookIsUnavailable() {
        IntegrationManager manager = new IntegrationManager(logger());
        manager.register(new FakeHook("worldedit", true,
                IntegrationStatus.unavailable("worldedit", "WorldEdit", true, "not installed")));
        manager.register(new FakeHook("luckperms", true,
                IntegrationStatus.available("luckperms", "LuckPerms", true, "5.5")));

        manager.probeAll(mock(Server.class));

        assertFalse(manager.requiredIntegrationsHealthy());
    }

    @Test
    void aFailingHookDoesNotPreventOthersFromBeingProbed() {
        IntegrationManager manager = new IntegrationManager(logger());
        IntegrationHook throwing = new IntegrationHook() {
            @Override
            public String id() {
                return "broken";
            }

            @Override
            public String displayName() {
                return "Broken";
            }

            @Override
            public boolean required() {
                return false;
            }

            @Override
            public IntegrationStatus probe(Server server) {
                throw new RuntimeException("boom");
            }
        };
        manager.register(throwing);
        manager.register(new FakeHook("luckperms", true,
                IntegrationStatus.available("luckperms", "LuckPerms", true, "5.5")));

        manager.probeAll(mock(Server.class));

        assertEquals(IntegrationHealth.UNAVAILABLE, manager.status("broken").orElseThrow().health());
        assertEquals(IntegrationHealth.AVAILABLE, manager.status("luckperms").orElseThrow().health());
        assertEquals(2, manager.all().size());
    }

    @Test
    void statusIsEmptyForUnknownId() {
        IntegrationManager manager = new IntegrationManager(logger());

        assertTrue(manager.status("unknown").isEmpty());
    }
}
