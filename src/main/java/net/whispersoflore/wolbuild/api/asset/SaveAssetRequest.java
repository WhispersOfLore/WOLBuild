package net.whispersoflore.wolbuild.api.asset;

import java.util.List;
import java.util.UUID;

/**
 * @param linkedSchematicId nullable; a pure-metadata asset with no schematic reference is valid.
 * @param projectId         nullable; required when {@code scope} is {@link AssetScope#PROJECT}.
 */
public record SaveAssetRequest(String name, String type, AssetScope scope, List<String> tags,
                                UUID linkedSchematicId, UUID projectId) {
}
