package net.whispersoflore.wolbuild.api.schematic;

/**
 * A saved schematic's own size -- relative, not tied to any world/absolute
 * coordinate (unlike {@code api.worldedit.RegionBounds}, which describes a
 * live selection's position in a specific world). A schematic is portable;
 * its dimensions travel with it.
 */
public record SchematicDimensions(int width, int height, int length) {

    public long volume() {
        return (long) width * height * length;
    }
}
