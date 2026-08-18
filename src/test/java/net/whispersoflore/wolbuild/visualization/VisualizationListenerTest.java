package net.whispersoflore.wolbuild.visualization;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
import net.whispersoflore.wolbuild.api.events.BuilderOperationCompletedEvent;
import net.whispersoflore.wolbuild.api.events.BuilderSessionEndEvent;
import net.whispersoflore.wolbuild.api.visualization.VisualizationService;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisualizationListenerTest {

    @Mock
    private VisualizationService visualization;
    @Mock
    private WorldEditService worldEdit;
    @Mock
    private Player actor;

    private final UUID actorId = UUID.randomUUID();
    private VisualizationListener listener;

    @BeforeEach
    void setUp() {
        listener = new VisualizationListener(visualization, worldEdit);
    }

    private void stubActorId() {
        lenient().when(actor.getUniqueId()).thenReturn(actorId);
    }

    @Test
    void ignoresFailedOperations() {
        BuilderOperationCompletedEvent event = new BuilderOperationCompletedEvent(actor, BuilderOperationType.SELECT, false);

        listener.onOperationCompleted(event);

        verify(visualization, never()).showSelection(any(), any());
        verify(visualization, never()).clear(any());
    }

    @Test
    void ignoresOperationsThatDoNotAffectTheSelection() {
        BuilderOperationCompletedEvent event = new BuilderOperationCompletedEvent(actor, BuilderOperationType.COPY, true);

        listener.onOperationCompleted(event);

        verify(visualization, never()).showSelection(any(), any());
        verify(visualization, never()).clear(any());
    }

    @Test
    void showsTheSelectionAfterASuccessfulSelect() {
        stubActorId();
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));
        BuilderOperationCompletedEvent event = new BuilderOperationCompletedEvent(actor, BuilderOperationType.SELECT, true);

        listener.onOperationCompleted(event);

        verify(visualization).showSelection(actor, bounds);
    }

    @Test
    void showsTheSelectionAfterASuccessfulSetPosition1() {
        stubActorId();
        RegionBounds bounds = new RegionBounds(new BlockPosition("world", 0, 0, 0), new BlockPosition("world", 9, 9, 9));
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.of(bounds));
        BuilderOperationCompletedEvent event = new BuilderOperationCompletedEvent(actor, BuilderOperationType.SET_POSITION_1, true);

        listener.onOperationCompleted(event);

        verify(visualization).showSelection(actor, bounds);
    }

    @Test
    void clearsWhenASelectionChangingOperationLeavesNoSelection() {
        stubActorId();
        when(worldEdit.currentSelection(actor)).thenReturn(Optional.empty());
        BuilderOperationCompletedEvent event = new BuilderOperationCompletedEvent(actor, BuilderOperationType.SET_POSITION_2, true);

        listener.onOperationCompleted(event);

        verify(visualization).clear(actorId);
    }

    @Test
    void clearsAfterClearSelectionWithoutQueryingWorldEdit() {
        stubActorId();
        BuilderOperationCompletedEvent event = new BuilderOperationCompletedEvent(actor, BuilderOperationType.CLEAR_SELECTION, true);

        listener.onOperationCompleted(event);

        verify(visualization).clear(actorId);
        verify(worldEdit, never()).currentSelection(any());
    }

    @Test
    void clearsOnSessionEnd() {
        BuilderSessionEndEvent event = new BuilderSessionEndEvent(actorId, BuilderSessionEndReason.PLAYER_REQUEST);

        listener.onSessionEnd(event);

        verify(visualization).clear(actorId);
    }
}
