package net.whispersoflore.wolbuild.api;

import java.util.Optional;

/**
 * Static entry point external plugins use to obtain the {@link WOLBuildApi}
 * (docs/api/Public-API.md: "Consumers obtain a versioned API entry point
 * after verifying WOLBuild availability").
 * <p>
 * {@link #install} and {@link #uninstall} are only meant to be called by the
 * WOLBuild plugin bootstrap itself, on enable and disable respectively.
 */
public final class WOLBuildAPI {

    private static volatile WOLBuildApi instance;

    private WOLBuildAPI() {
    }

    /**
     * @return the live API, or empty when WOLBuild is not currently enabled.
     */
    public static Optional<WOLBuildApi> get() {
        return Optional.ofNullable(instance);
    }

    public static void install(WOLBuildApi api) {
        instance = api;
    }

    public static void uninstall() {
        instance = null;
    }
}
