package net.whispersoflore.wolbuild.api.catalog;

import java.util.List;

/**
 * A single page of a bounded, paginated query result (docs/features/Asset-Library.md:
 * "Metadata queries must not eagerly load large payloads"; docs/ROADMAP.md
 * Phase 7 exit criterion: "large libraries remain paginated and scoped").
 * Shared across every catalog (Assets today; Schematics/Items later)
 * instead of each repository inventing its own paging shape.
 */
public record Page<T>(List<T> items, int page, int pageSize, long totalCount) {

    public int totalPages() {
        if (pageSize <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) totalCount / pageSize);
    }

    public boolean hasNext() {
        return (long) (page + 1) * pageSize < totalCount;
    }
}
