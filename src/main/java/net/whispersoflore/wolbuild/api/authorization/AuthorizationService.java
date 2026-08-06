package net.whispersoflore.wolbuild.api.authorization;

/**
 * Layered authorization entry point (ADR-007). Every execution path --
 * command, menu click, API call, delayed commit -- must call this instead
 * of checking permissions ad hoc, so GUI rendering stays advisory-only and
 * every decision is auditable.
 */
public interface AuthorizationService {

    AuthorizationDecision authorize(AuthorizationRequest request);
}
