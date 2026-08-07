package net.whispersoflore.wolbuild.builder;

import net.whispersoflore.wolbuild.api.builder.BuilderSession;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionState;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuilderSessionManagerTest {

    @Test
    void startCreatesAnActiveSession() {
        BuilderSessionManager manager = new BuilderSessionManager();
        UUID actor = UUID.randomUUID();

        BuilderSession session = manager.start(actor);

        assertEquals(BuilderSessionState.ACTIVE, session.state());
        assertEquals(actor, session.actorId());
        assertTrue(manager.isActive(actor));
        assertEquals(session, manager.get(actor).orElseThrow());
    }

    @Test
    void removeReturnsTheRemovedSessionAndClearsActiveState() {
        BuilderSessionManager manager = new BuilderSessionManager();
        UUID actor = UUID.randomUUID();
        manager.start(actor);

        assertTrue(manager.remove(actor).isPresent());

        assertFalse(manager.isActive(actor));
        assertTrue(manager.get(actor).isEmpty());
    }

    @Test
    void removeIsEmptyForAnUnknownActor() {
        BuilderSessionManager manager = new BuilderSessionManager();

        assertTrue(manager.remove(UUID.randomUUID()).isEmpty());
    }

    @Test
    void replaceOnlyAppliesWhenASessionIsAlreadyPresent() {
        BuilderSessionManager manager = new BuilderSessionManager();
        UUID actor = UUID.randomUUID();
        BuilderSession notStored = BuilderSession.start(actor);

        manager.replace(actor, notStored.withActiveTool("wand"));

        assertTrue(manager.get(actor).isEmpty(), "replace must not create a session that was never started");
    }

    @Test
    void replaceUpdatesAnExistingSession() {
        BuilderSessionManager manager = new BuilderSessionManager();
        UUID actor = UUID.randomUUID();
        BuilderSession session = manager.start(actor);

        manager.replace(actor, session.withActiveTool("wand"));

        assertEquals("wand", manager.get(actor).orElseThrow().activeTool());
    }

    @Test
    void allReturnsEverySession() {
        BuilderSessionManager manager = new BuilderSessionManager();
        manager.start(UUID.randomUUID());
        manager.start(UUID.randomUUID());

        assertEquals(2, manager.all().size());
    }
}
