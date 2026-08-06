package net.whispersoflore.wolbuild.core;

/**
 * Typed view of the {@code core:} section of config.yml
 * (docs/CONFIGURATION.md "Core Settings"). Other sections belong to the
 * modules that own them and do not exist yet in the foundation phase.
 */
public record CoreConfig(boolean debug, String language) {

    public static final String DEFAULT_LANGUAGE = "en_US";

    public static CoreConfig defaults() {
        return new CoreConfig(false, DEFAULT_LANGUAGE);
    }
}
