package net.whispersoflore.wolbuild.visualization;

import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import org.bukkit.Particle;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticleVisualizationServiceTest {

    @Mock
    private Server server;
    @Mock
    private Plugin plugin;
    @Mock
    private BukkitScheduler scheduler;
    @Mock
    private Player player;
    @Mock
    private World world;
    @Mock
    private BukkitTask task;

    private ParticleVisualizationService service;
    private final UUID playerId = UUID.randomUUID();
    private final RegionBounds bounds = new RegionBounds(
            new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 1, 1, 1));

    @BeforeEach
    void setUp() {
        service = new ParticleVisualizationService(server, plugin);
        lenient().when(player.getUniqueId()).thenReturn(playerId);
    }

    @Test
    void showSelectionDoesNothingWhenTheWorldIsUnknown() {
        when(server.getWorld("world")).thenReturn(null);

        service.showSelection(player, bounds);

        verify(server, never()).getScheduler();
    }

    @Test
    void showSelectionSchedulesARepeatingTask() {
        when(server.getWorld("world")).thenReturn(world);
        when(server.getScheduler()).thenReturn(scheduler);
        when(scheduler.runTaskTimer(eq(plugin), any(Runnable.class), eq(0L), eq(10L))).thenReturn(task);

        service.showSelection(player, bounds);

        verify(scheduler).runTaskTimer(eq(plugin), any(Runnable.class), eq(0L), eq(10L));
    }

    @Test
    void showSelectionCancelsAnyPreviousTaskForThatPlayer() {
        when(server.getWorld("world")).thenReturn(world);
        when(server.getScheduler()).thenReturn(scheduler);
        BukkitTask first = mock(BukkitTask.class);
        BukkitTask second = mock(BukkitTask.class);
        when(scheduler.runTaskTimer(eq(plugin), any(Runnable.class), eq(0L), eq(10L))).thenReturn(first, second);

        service.showSelection(player, bounds);
        service.showSelection(player, bounds);

        verify(first).cancel();
    }

    @Test
    void clearCancelsTheTrackedTask() {
        when(server.getWorld("world")).thenReturn(world);
        when(server.getScheduler()).thenReturn(scheduler);
        when(scheduler.runTaskTimer(eq(plugin), any(Runnable.class), eq(0L), eq(10L))).thenReturn(task);
        service.showSelection(player, bounds);

        service.clear(playerId);

        verify(task).cancel();
    }

    @Test
    void clearOnAnUntrackedPlayerDoesNotThrow() {
        service.clear(UUID.randomUUID());
    }

    @Test
    void theScheduledTaskAutoClearsWhenThePlayerGoesOffline() {
        lenient().when(player.isOnline()).thenReturn(false);
        when(server.getWorld("world")).thenReturn(world);
        when(server.getScheduler()).thenReturn(scheduler);
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        when(scheduler.runTaskTimer(eq(plugin), captor.capture(), eq(0L), eq(10L))).thenReturn(task);

        service.showSelection(player, bounds);
        captor.getValue().run();

        verify(task).cancel();
        verify(world, never()).spawnParticle(any(Particle.class), anyDouble(), anyDouble(), anyDouble(), anyInt());
    }

    @Test
    void theScheduledTaskDrawsParticlesWhileThePlayerIsOnline() {
        lenient().when(player.isOnline()).thenReturn(true);
        when(server.getWorld("world")).thenReturn(world);
        when(server.getScheduler()).thenReturn(scheduler);
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        when(scheduler.runTaskTimer(eq(plugin), captor.capture(), eq(0L), eq(10L))).thenReturn(task);

        service.showSelection(player, bounds);
        captor.getValue().run();

        verify(world, atLeastOnce()).spawnParticle(any(Particle.class), anyDouble(), anyDouble(), anyDouble(), eq(1));
        verify(task, never()).cancel();
    }
}
