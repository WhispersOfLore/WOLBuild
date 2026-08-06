package net.whispersoflore.wolbuild.core;

import java.util.function.BooleanSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thin wrapper over the plugin's {@link Logger} that gates verbose output
 * behind the configured {@code core.debug} flag (docs/CONFIGURATION.md).
 * The underlying Paper logger already applies the plugin-name prefix, so
 * this class adds no formatting of its own -- only the debug gate.
 */
public final class WolLogger {

    private final Logger delegate;
    private final BooleanSupplier debugEnabled;

    public WolLogger(Logger delegate, BooleanSupplier debugEnabled) {
        this.delegate = delegate;
        this.debugEnabled = debugEnabled;
    }

    public void info(String message) {
        delegate.info(message);
    }

    public void warn(String message) {
        delegate.warning(message);
    }

    public void error(String message, Throwable cause) {
        delegate.log(Level.SEVERE, message, cause);
    }

    public void error(String message) {
        delegate.severe(message);
    }

    public void debug(String message) {
        if (debugEnabled.getAsBoolean()) {
            delegate.info("[debug] " + message);
        }
    }
}
