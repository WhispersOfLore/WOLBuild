package net.whispersoflore.wolbuild.api.builder;

/**
 * Session state machine per docs/features/Builder-Mode.md's Engineering
 * Specification. Phase 4 only drives ACTIVE (session present) and the
 * implicit INACTIVE (session absent from the registry, never a stored
 * entry). ACTIVATING, RESTRICTED, and ENDING are reserved for phases that
 * add real asynchronous activation (managed inventory snapshot/HUD apply)
 * and live permission-revocation handling -- not invented ahead of a real
 * use, but declared now so those phases don't need an enum-breaking change.
 */
public enum BuilderSessionState {
    INACTIVE,
    ACTIVATING,
    ACTIVE,
    RESTRICTED,
    ENDING,
    ENDED
}
