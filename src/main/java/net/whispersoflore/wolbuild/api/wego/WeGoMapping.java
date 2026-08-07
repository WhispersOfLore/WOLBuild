package net.whispersoflore.wolbuild.api.wego;

import java.time.Instant;
import java.util.UUID;

/**
 * A durable, administrator-defined link between an external WeGo identity
 * and a local WOLBuild resource (docs/features/WeGo-Integration.md:
 * {@code WeGoMapping {externalType, externalId, localType, localId,
 * authorityMode}}). {@code externalId} is an opaque string, never a WeGo
 * type -- WOLBuild treats it as untrusted input to validate, not authority
 * (docs/features/WeGo-Integration.md: "external IDs are validated and
 * never treated as authority by default").
 */
public record WeGoMapping(
        UUID id,
        String externalType,
        String externalId,
        String localType,
        UUID localId,
        MappingAuthorityMode authorityMode,
        Instant createdAt
) {
}
