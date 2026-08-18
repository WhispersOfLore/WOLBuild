package net.whispersoflore.wolbuild.api.pattern;

/**
 * One weighted entry of a {@link PatternRecord} (docs/features/WorldEdit-Tools.md
 * "Pattern Library"). {@code blockId} is WorldEdit block input syntax (e.g.
 * {@code "minecraft:stone_bricks"} or a bare {@code "stone_bricks"}), never
 * validated here -- {@link PatternService#asWorldEditInput} composes these
 * into a single WorldEdit pattern string and lets WorldEdit's own parser be
 * the single source of truth for what's a valid block. {@code weight} is a
 * relative share, not required to sum to 100 across a pattern's blocks --
 * WorldEdit's weighted-pattern syntax normalizes it.
 */
public record PatternBlock(String blockId, double weight) {
}
