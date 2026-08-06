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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorldEditHookTest {

    @Mock
    private Server server;
    @Mock
    private PluginManager pluginManager;

    private final WorldEditHook hook = new WorldEditHook();

    private void withPluginManager() {
        when(server.getPluginManager()).thenReturn(pluginManager);
    }

    @Test
    void unavailableWhenNotInstalled() {
        withPluginManager();
        when(pluginManager.getPlugin("WorldEdit")).thenReturn(null);

        IntegrationStatus status = hook.probe(server);

        assertEquals(IntegrationHealth.UNAVAILABLE, status.health());
        assertTrue(status.required());
        assertEquals("worldedit", status.id());
    }

    @Test
    void unavailableWhenInstalledButDisabled() {
        withPluginManager();
        Plugin plugin = mock(Plugin.class);
        when(plugin.isEnabled()).thenReturn(false);
        when(pluginManager.getPlugin("WorldEdit")).thenReturn(plugin);

        IntegrationStatus status = hook.probe(server);

        assertEquals(IntegrationHealth.UNAVAILABLE, status.health());
    }

    @Test
    void availableWithDetectedVersionWhenEnabled() {
        withPluginManager();
        Plugin plugin = mock(Plugin.class);
        PluginMeta meta = mock(PluginMeta.class);
        when(plugin.isEnabled()).thenReturn(true);
        when(plugin.getPluginMeta()).thenReturn(meta);
        when(meta.getVersion()).thenReturn("7.4.4");
        when(pluginManager.getPlugin("WorldEdit")).thenReturn(plugin);

        IntegrationStatus status = hook.probe(server);

        assertEquals(IntegrationHealth.AVAILABLE, status.health());
        assertEquals("7.4.4", status.detectedVersion());
    }
}
