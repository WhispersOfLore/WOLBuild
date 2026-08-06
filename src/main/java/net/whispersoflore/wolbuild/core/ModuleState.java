package net.whispersoflore.wolbuild.core;

/**
 * Lifecycle state of a registered {@link Module}, tracked by
 * {@link ModuleManager} (docs/ARCHITECTURE.md "Module Manager: ... Track
 * module status").
 */
public enum ModuleState {
    REGISTERED,
    ENABLING,
    ENABLED,
    DISABLING,
    DISABLED,
    FAILED
}
