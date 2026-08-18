package net.whispersoflore.wolbuild.visualization;

import net.whispersoflore.wolbuild.api.visualization.VisualizationService;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import org.bukkit.Particle;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The real {@link VisualizationService} implementation (docs/adr/ADR-006).
 * Draws a wireframe box along the selection's 12 edges with periodic
 * {@link Particle#END_ROD} points -- never a real block. Each render is a
 * repeating scheduler task, capped at {@link #DURATION_TICKS}, that expires
 * on its own or is cancelled early by {@link #clear}; starting a new
 * render for the same player always cancels the previous one first, so at
 * most one task per player ever exists (no leaked handles across repeated
 * selection changes).
 */
public final class ParticleVisualizationService implements VisualizationService {

    private static final Particle PARTICLE = Particle.END_ROD;
    private static final double STEP = 0.5;
    private static final long PERIOD_TICKS = 10L;
    private static final long DURATION_TICKS = 30L * 20L;

    private final Server server;
    private final Plugin plugin;
    private final Map<UUID, BukkitTask> tasks = new ConcurrentHashMap<>();

    public ParticleVisualizationService(Server server, Plugin plugin) {
        this.server = server;
        this.plugin = plugin;
    }

    @Override
    public void showSelection(Player player, RegionBounds bounds) {
        clear(player.getUniqueId());
        World world = server.getWorld(bounds.min().world());
        if (world == null) {
            return;
        }

        UUID playerId = player.getUniqueId();
        BukkitTask task = server.getScheduler().runTaskTimer(plugin, new Runnable() {
            private long elapsed = 0L;

            @Override
            public void run() {
                if (!player.isOnline() || elapsed >= DURATION_TICKS) {
                    clear(playerId);
                    return;
                }
                drawBox(world, bounds);
                elapsed += PERIOD_TICKS;
            }
        }, 0L, PERIOD_TICKS);
        tasks.put(playerId, task);
    }

    @Override
    public void clear(UUID playerId) {
        BukkitTask task = tasks.remove(playerId);
        if (task != null) {
            task.cancel();
        }
    }

    private void drawBox(World world, RegionBounds bounds) {
        double minX = bounds.min().x();
        double minY = bounds.min().y();
        double minZ = bounds.min().z();
        double maxX = bounds.max().x() + 1;
        double maxY = bounds.max().y() + 1;
        double maxZ = bounds.max().z() + 1;

        // Bottom face
        drawLine(world, minX, minY, minZ, maxX, minY, minZ);
        drawLine(world, maxX, minY, minZ, maxX, minY, maxZ);
        drawLine(world, maxX, minY, maxZ, minX, minY, maxZ);
        drawLine(world, minX, minY, maxZ, minX, minY, minZ);
        // Top face
        drawLine(world, minX, maxY, minZ, maxX, maxY, minZ);
        drawLine(world, maxX, maxY, minZ, maxX, maxY, maxZ);
        drawLine(world, maxX, maxY, maxZ, minX, maxY, maxZ);
        drawLine(world, minX, maxY, maxZ, minX, maxY, minZ);
        // Verticals
        drawLine(world, minX, minY, minZ, minX, maxY, minZ);
        drawLine(world, maxX, minY, minZ, maxX, maxY, minZ);
        drawLine(world, maxX, minY, maxZ, maxX, maxY, maxZ);
        drawLine(world, minX, minY, maxZ, minX, maxY, maxZ);
    }

    private void drawLine(World world, double x1, double y1, double z1, double x2, double y2, double z2) {
        double distance = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2) + Math.pow(z2 - z1, 2));
        int steps = Math.max(1, (int) (distance / STEP));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            world.spawnParticle(PARTICLE, x1 + (x2 - x1) * t, y1 + (y2 - y1) * t, z1 + (z2 - z1) * t, 1);
        }
    }
}
