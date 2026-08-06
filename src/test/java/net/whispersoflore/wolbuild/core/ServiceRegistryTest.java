package net.whispersoflore.wolbuild.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceRegistryTest {

    @Test
    void registerAndGetRoundTrips() {
        ServiceRegistry registry = new ServiceRegistry();
        String value = "hello";

        registry.register(String.class, value);

        assertEquals(value, registry.get(String.class).orElseThrow());
    }

    @Test
    void getReturnsEmptyForUnregisteredType() {
        ServiceRegistry registry = new ServiceRegistry();

        assertTrue(registry.get(Integer.class).isEmpty());
    }

    @Test
    void requireThrowsForUnregisteredType() {
        ServiceRegistry registry = new ServiceRegistry();

        assertThrows(IllegalStateException.class, () -> registry.require(Integer.class));
    }

    @Test
    void clearRemovesEverything() {
        ServiceRegistry registry = new ServiceRegistry();
        registry.register(String.class, "hello");

        registry.clear();

        assertTrue(registry.get(String.class).isEmpty());
    }
}
