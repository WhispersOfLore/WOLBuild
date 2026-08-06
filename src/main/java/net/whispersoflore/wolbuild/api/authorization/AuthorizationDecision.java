package net.whispersoflore.wolbuild.api.authorization;

/**
 * A typed authorization outcome (ADR-007: "Authorization produces a typed
 * decision and reason code, not a Boolean hidden in UI logic").
 *
 * @param reasonCode stable machine-readable code, e.g. "base-permission-denied"
 * @param message    human-readable detail, or null when {@code result} is ALLOWED
 */
public record AuthorizationDecision(AuthorizationResult result, String reasonCode, String message) {

    public boolean allowed() {
        return result == AuthorizationResult.ALLOWED;
    }

    public static AuthorizationDecision allow(String reasonCode) {
        return new AuthorizationDecision(AuthorizationResult.ALLOWED, reasonCode, null);
    }

    public static AuthorizationDecision deny(String reasonCode, String message) {
        return new AuthorizationDecision(AuthorizationResult.DENIED, reasonCode, message);
    }
}
