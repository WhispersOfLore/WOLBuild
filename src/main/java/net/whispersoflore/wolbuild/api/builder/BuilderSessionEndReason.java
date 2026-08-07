package net.whispersoflore.wolbuild.api.builder;

/**
 * Why a session ended (docs/features/Builder-Mode.md: "remove managed state
 * on exit, disconnect, timeout, or revocation").
 */
public enum BuilderSessionEndReason {
    PLAYER_REQUEST,
    DISCONNECT,
    TIMEOUT,
    PERMISSION_REVOKED,
    ADMIN_FORCE,
    ERROR
}
