package net.whispersoflore.wolbuild.api.asset;

import net.whispersoflore.wolbuild.api.catalog.Page;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

/**
 * WOLBuild's sole entry point onto the asset catalog (ADR-004). GUI and
 * command code call this instead of touching storage directly. "Browser"
 * (docs/features/Asset-Library.md) means this service is searchable and
 * paginated -- the actual browser GUI is a later phase, matching how
 * Phase 6's {@code SchematicService} also shipped without a menu.
 */
public interface AssetService {

    SaveAssetResult save(Player player, SaveAssetRequest request);

    Optional<AssetRecord> get(UUID assetId);

    /** {@code page} is zero-indexed. Never eagerly loads more than one page (ADR-004). */
    Page<AssetRecord> search(AssetQuery query, int page, int pageSize);
}
