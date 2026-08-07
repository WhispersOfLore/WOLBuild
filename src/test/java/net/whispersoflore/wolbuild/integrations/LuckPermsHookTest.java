package net.whispersoflore.wolbuild.integrations;

import io.papermc.paper.plugin.configuration.PluginMeta;
import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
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
}
