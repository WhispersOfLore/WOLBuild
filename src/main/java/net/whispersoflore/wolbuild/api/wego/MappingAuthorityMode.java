package net.whispersoflore.wolbuild.api.wego;

/**
 * Whether a mapped WeGo identity is ever allowed to influence WOLBuild
 * workflows, or is link-only bookkeeping. docs/features/WeGo-Integration.md:
 * "retains local policy as the safe default unless an administrator
 * explicitly configures authority mapping." No module reads this field to
 * change authorization behavior yet -- whether/how a mapping should ever
 * feed {@code AuthorizationService} is an open owner decision
 * (docs/ARCHITECTURE_REVIEW.md "Remaining decisions": "WeGo mapping
 * direction and whether any future write-back... is ever permitted").
 * Storing the administrator's explicit choice now, without wiring it into
 * any decision path, keeps that future choice possible without guessing at
 * its semantics today.
 */
public enum MappingAuthorityMode {
    LOCAL,
    EXTERNAL
}
