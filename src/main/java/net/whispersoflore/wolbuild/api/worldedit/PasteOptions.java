package net.whispersoflore.wolbuild.api.worldedit;

/**
 * Parameters for a raw clipboard paste (ADR-005: this is the "execution"
 * primitive -- policy about whether a paste is even allowed to happen yet
 * belongs to the Schematic/Placement module's preview/confirm pipeline,
 * not this adapter).
 */
public record PasteOptions(BlockPosition target, boolean ignoreAirBlocks, boolean copyEntities, boolean copyBiomes) {

    public static PasteOptions at(BlockPosition target) {
        return new PasteOptions(target, false, true, true);
    }
}
