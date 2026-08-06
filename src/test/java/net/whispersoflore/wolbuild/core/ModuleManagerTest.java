package net.whispersoflore.wolbuild.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModuleManagerTest {

    private static ModuleManager newManager() {
        return new ModuleManager(new ServiceRegistry(), new WolLogger(Logger.getLogger("test"), () -> false));
    }

    private static final class RecordingModule implements Module {
        private final String id;
        private final boolean failOnEnable;
        private final List<String> events;

        RecordingModule(String id, boolean failOnEnable, List<String> events) {
            this.id = id;
            this.failOnEnable = failOnEnable;
            this.events = events;
        }

        @Override
        public String id() {
            return id;
        }

        @Override
        public String name() {
            return id;
        }

        @Override
        public void enable(ServiceRegistry services) throws Exception {
            if (failOnEnable) {
                throw new IllegalStateException("boom");
            }
            events.add("enable:" + id);
        }

        @Override
        public void disable() {
            events.add("disable:" + id);
        }
    }

    @Test
    void enableAllIsolatesOneModulesFailureFromTheRest() {
        List<String> events = new ArrayList<>();
        ModuleManager manager = newManager();
        manager.register(new RecordingModule("a", false, events));
        manager.register(new RecordingModule("b", true, events));
        manager.register(new RecordingModule("c", false, events));

        manager.enableAll();

        assertEquals(ModuleState.ENABLED, manager.state("a"));
        assertEquals(ModuleState.FAILED, manager.state("b"));
        assertEquals(ModuleState.ENABLED, manager.state("c"));
        assertEquals(List.of("enable:a", "enable:c"), events);
    }

    @Test
    void disableAllRunsInReverseRegistrationOrderAndSkipsNonEnabledModules() {
        List<String> events = new ArrayList<>();
        ModuleManager manager = newManager();
        manager.register(new RecordingModule("a", false, events));
        manager.register(new RecordingModule("b", true, events));
        manager.register(new RecordingModule("c", false, events));
        manager.enableAll();
        events.clear();

        manager.disableAll();

        assertEquals(List.of("disable:c", "disable:a"), events);
        assertEquals(ModuleState.DISABLED, manager.state("a"));
        assertEquals(ModuleState.FAILED, manager.state("b"));
        assertEquals(ModuleState.DISABLED, manager.state("c"));
    }

    @Test
    void registeringTheSameIdTwiceFails() {
        ModuleManager manager = newManager();
        manager.register(new RecordingModule("a", false, new ArrayList<>()));

        assertThrows(IllegalStateException.class,
                () -> manager.register(new RecordingModule("a", false, new ArrayList<>())));
    }

    @Test
    void enablingAnUnregisteredIdFails() {
        ModuleManager manager = newManager();

        assertThrows(IllegalArgumentException.class, () -> manager.enable("missing"));
    }
}
