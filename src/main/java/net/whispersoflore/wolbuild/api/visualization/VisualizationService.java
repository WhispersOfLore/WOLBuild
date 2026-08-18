package net.whispersoflore.wolbuild.api.visualization;

import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Ephemeral, player-scoped rendering of a WorldEdit selection boundary
 * (docs/adr/ADR-006 "Ephemeral Preview Layer", docs/features/WorldEdit-Tools.md
 * "Visual Selections"). Never places real blocks -- implementations use a
 * client-visible-only effect (particles, display entities) with an explicit
 * lifecycle, matching ADR-006's rejection of "temporary block placement."
 */
public interface VisualizationService {

    /** Renders {@code bounds}'s outline for {@code player} until it expires or {@link #clear} is called. */
    void showSelection(Player player, RegionBounds bounds);

    /** Stops rendering for {@code playerId}, if anything is currently shown. */
    void clear(UUID playerId);
}
