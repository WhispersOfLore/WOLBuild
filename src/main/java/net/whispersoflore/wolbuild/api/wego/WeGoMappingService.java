package net.whispersoflore.wolbuild.api.wego;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The public entry point for WeGo identity mapping
 * (docs/features/WeGo-Integration.md). Every method is permission-gated,
 * including the reads: mapping data links WOLBuild resources to an
 * external ecosystem's identities, which the feature doc calls out as
 * needing its own leak protection ("must not leak WeGo data through
 * WOLBuild UI or API without a matching scope/permission decision") --
 * stronger than the unauthenticated-read precedent used by
 * {@code AssetService#get}/{@code SchematicService#get}, which return
 * WOLBuild's own catalog data, not another ecosystem's identifiers.
 */
public interface WeGoMappingService {

    MappingResult define(Player actor, DefineMappingRequest request);

    MappingResult remove(Player actor, UUID mappingId);

    Optional<WeGoMapping> resolveByExternal(Player actor, String externalType, String externalId);

    /** All defined mappings. Empty (not denied-with-reason) when the actor lacks permission -- fail closed. */
    List<WeGoMapping> list(Player actor);
}
