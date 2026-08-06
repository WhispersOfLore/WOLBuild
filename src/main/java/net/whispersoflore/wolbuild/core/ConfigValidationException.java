package net.whispersoflore.wolbuild.core;

/**
 * Thrown when config.yml contains a value that fails validation
 * (docs/CONFIGURATION.md "Configuration Validation": missing values,
 * invalid values, unsupported options).
 */
public final class ConfigValidationException extends RuntimeException {

    public ConfigValidationException(String message) {
        super(message);
    }
}
