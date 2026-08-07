package net.whispersoflore.wolbuild.api.catalog;

import java.util.List;
import java.util.UUID;

/**
 * A thin, personal, cross-cutting overlay shared by every catalog UI
 * (docs/ARCHITECTURE_REVIEW.md module layout: "Favorites and Recent Items
 * are not modules; they are thin, personal, cross-cutting overlays...
 * implemented as a shared service"). Not gated by a dedicated permission
 * node -- docs/PERMISSIONS.md has none for favorites, and
 * docs/ARCHITECTURE_REVIEW.md's Permission model says to extend the table
 * first rather than invent one; gated by the base {@code wolbuild.use}
 * node instead.
 */
public interface FavoritesService {

    void add(UUID playerId, String resourceType, UUID resourceId);

    void remove(UUID playerId, String resourceType, UUID resourceId);

    /** Newest first. */
    List<FavoriteRecord> list(UUID playerId);
}
