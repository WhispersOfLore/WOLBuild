package net.whispersoflore.wolbuild.api.asset;

import java.util.List;
import java.util.UUID;

/**
 * A search filter for {@code AssetService#search} (docs/features/Asset-Library.md:
 * "Configure sources, categories, quotas, search/pagination"). Any field
 * left {@code null}/empty is not filtered on.
 *
 * @param type      nullable; exact match against {@link AssetRecord#type()}
 * @param tags      must-contain-all-of; empty means no tag filter
 * @param scope     nullable; exact match against {@link AssetRecord#scope()}
 * @param owner     nullable; exact match against {@link AssetRecord#owner()}
 * @param projectId nullable; exact match against {@link AssetRecord#projectId()}
 */
public record AssetQuery(String type, List<String> tags, AssetScope scope, UUID owner, UUID projectId) {

    public static AssetQuery all() {
        return new AssetQuery(null, List.of(), null, null, null);
    }
}
