package net.whispersoflore.wolbuild.api.worldedit;

/**
 * Provider-neutral bounding box snapshot of a WorldEdit selection or
 * clipboard region -- never the WorldEdit {@code Region} object itself
 * (docs/api/Plugin-Hooks.md: "Provider objects remain inside the adapter").
 */
public record RegionBounds(BlockPosition min, BlockPosition max) {

    public int width() {
        return max.x() - min.x() + 1;
    }

    public int height() {
        return max.y() - min.y() + 1;
    }

    public int length() {
        return max.z() - min.z() + 1;
    }

    public long volume() {
        return (long) width() * height() * length();
    }
}
