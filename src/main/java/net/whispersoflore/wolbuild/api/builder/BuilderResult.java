package net.whispersoflore.wolbuild.api.builder;

/**
 * Outcome of a session action ({@code startSession}/{@code endSession}) or
 * an operation ({@code submitOperation}) -- one result shape for both,
 * matching the typed-decision pattern already used by
 * {@code AuthorizationDecision} and {@code OperationResult} elsewhere in
 * this codebase.
 */
public record BuilderResult(boolean success, String reasonCode, String message) {

    public static BuilderResult success(String reasonCode) {
        return new BuilderResult(true, reasonCode, null);
    }

    public static BuilderResult failure(String reasonCode, String message) {
        return new BuilderResult(false, reasonCode, message);
    }
}
