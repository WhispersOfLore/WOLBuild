package net.whispersoflore.wolbuild.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Type-keyed lookup for shared systems (ADR-002: "Dependency injection
 * composes implementations at the plugin boundary"). Modules and services
 * look each other up here instead of holding static references, so
 * lifecycle and testing stay clean.
 */
public final class ServiceRegistry {

    private final Map<Class<?>, Object> services = new LinkedHashMap<>();

    public <T> void register(Class<T> type, T instance) {
        services.put(type, instance);
    }

    public <T> Optional<T> get(Class<T> type) {
        return Optional.ofNullable(type.cast(services.get(type)));
    }

    public <T> T require(Class<T> type) {
        return get(type).orElseThrow(() ->
                new IllegalStateException("No service registered for " + type.getName()));
    }

    public Map<Class<?>, Object> snapshot() {
        return Collections.unmodifiableMap(services);
    }

    public void clear() {
        services.clear();
    }
}
