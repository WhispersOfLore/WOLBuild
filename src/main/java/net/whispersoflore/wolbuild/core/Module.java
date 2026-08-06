package net.whispersoflore.wolbuild.core;

/**
 * A bounded WOLBuild feature module (docs/ARCHITECTURE.md "Module Layer").
 * No concrete module exists yet in the foundation phase; Builder,
 * Schematic/Placement, Assets/Items, and Projects register here starting
 * with Phase 4.
 */
public interface Module {

    /**
     * Stable identifier, e.g. "builder". Used for lookup and diagnostics.
     */
    String id();

    /**
     * Human-readable name for diagnostics and staff-facing output.
     */
    String name();

    /**
     * Called once, in registration order, during plugin enable. Throwing
     * marks the module {@link ModuleState#FAILED} without affecting other
     * modules.
     */
    void enable(ServiceRegistry services) throws Exception;

    /**
     * Called once, in reverse registration order, during plugin disable.
     * Must not throw; clean up defensively.
     */
    void disable();
}
