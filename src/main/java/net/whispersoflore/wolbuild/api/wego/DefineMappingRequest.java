package net.whispersoflore.wolbuild.api.wego;

import java.util.UUID;

/** {@code authorityMode} may be null; {@link WeGoMappingService} defaults it to {@link MappingAuthorityMode#LOCAL}. */
public record DefineMappingRequest(
        String externalType,
        String externalId,
        String localType,
        UUID localId,
        MappingAuthorityMode authorityMode
) {
}
