package net.whispersoflore.wolbuild.visualization;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.events.BuilderOperationCompletedEvent;
import net.whispersoflore.wolbuild.api.events.BuilderSessionEndEvent;
import net.whispersoflore.wolbuild.api.visualization.VisualizationService;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Set;

/**
 * Bridges Builder Engine events to {@link VisualizationService} (docs/features/WorldEdit-Tools.md
 * "Visual Selections"). Deliberately event-driven rather than a direct
 * {@code VisualizationModule} dependency on {@code BuilderModule}
 * (docs/ARCHITECTURE.md "Modules should not directly depend on other
 * modules") -- this listener only needs the Bukkit event bus and {@link WorldEditService},
 * the same decoupling {@code SchematicMenu}/{@code BuilderMenu} already get
 * from routing everything through services and events instead of each
 * other.
 */
public final class VisualizationListener implements Listener {

    private static final Set<BuilderOperationType> SELECTION_CHANGING = Set.of(
            BuilderOperationType.SELECT, BuilderOperationType.SET_POSITION_1, BuilderOperationType.SET_POSITION_2);

    private final VisualizationService visualization;
    private final WorldEditService worldEdit;

    public VisualizationListener(VisualizationService visualization, WorldEditService worldEdit) {
        this.visualization = visualization;
        this.worldEdit = worldEdit;
    }

    @EventHandler
    public void onOperationCompleted(BuilderOperationCompletedEvent event) {
        if (!event.success()) {
            return;
        }
        Player actor = event.actor();
        if (event.type() == BuilderOperationType.CLEAR_SELECTION) {
            visualization.clear(actor.getUniqueId());
            return;
        }
        if (SELECTION_CHANGING.contains(event.type())) {
            worldEdit.currentSelection(actor)
                    .ifPresentOrElse(bounds -> visualization.showSelection(actor, bounds),
                            () -> visualization.clear(actor.getUniqueId()));
        }
    }

    @EventHandler
    public void onSessionEnd(BuilderSessionEndEvent event) {
        visualization.clear(event.actorId());
    }
}
