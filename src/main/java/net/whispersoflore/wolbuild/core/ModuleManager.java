package net.whispersoflore.wolbuild.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Registers, enables, disables, and tracks {@link Module} status
 * (docs/ARCHITECTURE.md "Module Manager"). One module's failure to enable
 * is isolated and does not prevent the others from starting, matching the
 * failure-isolation rule used throughout the documentation (extensions,
 * listeners, optional integrations).
 */
public final class ModuleManager {

    private final ServiceRegistry services;
    private final WolLogger logger;
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final Map<String, ModuleState> states = new LinkedHashMap<>();

    public ModuleManager(ServiceRegistry services, WolLogger logger) {
        this.services = services;
        this.logger = logger;
    }

    public void register(Module module) {
        if (modules.containsKey(module.id())) {
            throw new IllegalStateException("Module already registered: " + module.id());
        }
        modules.put(module.id(), module);
        states.put(module.id(), ModuleState.REGISTERED);
    }

    /** Enables every registered module, in registration order. */
    public void enableAll() {
        for (String id : modules.keySet()) {
            enable(id);
        }
    }

    public void enable(String id) {
        Module module = requireModule(id);
        states.put(id, ModuleState.ENABLING);
        try {
            module.enable(services);
            states.put(id, ModuleState.ENABLED);
            logger.debug("Module enabled: " + id);
        } catch (Exception e) {
            states.put(id, ModuleState.FAILED);
            logger.error("Module failed to enable: " + id, e);
        }
    }

    /** Disables every enabled module, in reverse registration order. */
    public void disableAll() {
        List<String> ids = new ArrayList<>(modules.keySet());
        Collections.reverse(ids);
        for (String id : ids) {
            disable(id);
        }
    }

    public void disable(String id) {
        Module module = requireModule(id);
        if (states.get(id) != ModuleState.ENABLED) {
            return;
        }
        states.put(id, ModuleState.DISABLING);
        try {
            module.disable();
        } catch (Exception e) {
            logger.error("Module threw while disabling: " + id, e);
        }
        states.put(id, ModuleState.DISABLED);
    }

    public ModuleState state(String id) {
        return states.getOrDefault(id, null);
    }

    public Optional<Module> module(String id) {
        return Optional.ofNullable(modules.get(id));
    }

    public List<String> moduleIds() {
        return List.copyOf(modules.keySet());
    }

    private Module requireModule(String id) {
        Module module = modules.get(id);
        if (module == null) {
            throw new IllegalArgumentException("No module registered with id: " + id);
        }
        return module;
    }
}
