package net.whispersoflore.wolbuild.api.asset;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * docs/features/Asset-Library.md: {@code Asset {id, type, owner, scope,
 * metadata, policy, payloadRef, revision}}. {@code type} is a free-form
 * category string (e.g. "structure", "decoration") -- ADR-004 doesn't fix
 * an enum, and the Item Browser's own {@code CatalogItem} type (a
 * different, provider-adapter-backed catalog, not built this phase) isn't
 * unified with this one. {@code metadata}/{@code policy} aren't separate
 * fields: {@code tags} carries searchable metadata, and access policy is
 * entirely {@code scope} + {@code owner} + {@code projectId} + permission
 * nodes -- a project role only ever narrows access on top of those
 * (ADR-007), it never grants extra policy this record would need to carry.
 *
 * @param linkedSchematicId nullable; ADR-004: "assets may reference schematics
 *                          but are not schematics" -- this is that reference,
 *                          never a duplicated payload.
 * @param projectId         nullable; set only when {@code scope} is {@link AssetScope#PROJECT} (Phase 8).
 */
public record AssetRecord(
        UUID id,
        String name,
        String type,
        UUID owner,
        AssetScope scope,
        UUID projectId,
        List<String> tags,
        UUID linkedSchematicId,
        int revision,
        Instant createdAt
) {
}
