package net.whispersoflore.wolbuild.pattern;

import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Starter patterns seeded into a fresh {@code patterns.yml} so the library
 * isn't empty on first install (docs/features/WorldEdit-Tools.md "Pattern
 * Library" example list). Administrators/builders are expected to curate
 * their own set from here via {@code /wolbuild patterns} -- these are a
 * usable starting point, not a fixed catalog.
 */
final class DefaultPatterns {

    private DefaultPatterns() {
    }

    static List<PatternRecord> seed() {
        Instant now = Instant.now();
        return List.of(
                pattern("Stone Pat 1", "General", now,
                        new PatternBlock("stone", 60),
                        new PatternBlock("cobblestone", 40)),
                pattern("Stone Pat 2", "General", now,
                        new PatternBlock("stone", 40),
                        new PatternBlock("andesite", 30),
                        new PatternBlock("diorite", 30)),
                pattern("Castle Wall", "Castle", now,
                        new PatternBlock("stone_bricks", 50),
                        new PatternBlock("cobblestone", 20),
                        new PatternBlock("mossy_cobblestone", 20),
                        new PatternBlock("mossy_stone_bricks", 10)),
                pattern("Dark Castle", "Castle", now,
                        new PatternBlock("blackstone", 45),
                        new PatternBlock("polished_blackstone_bricks", 35),
                        new PatternBlock("cracked_polished_blackstone_bricks", 20)),
                pattern("Mossy Ruins", "Ruins", now,
                        new PatternBlock("mossy_cobblestone", 40),
                        new PatternBlock("cobblestone", 25),
                        new PatternBlock("cracked_stone_bricks", 20),
                        new PatternBlock("moss_block", 15)),
                pattern("Path Mix", "Terrain", now,
                        new PatternBlock("gravel", 40),
                        new PatternBlock("coarse_dirt", 35),
                        new PatternBlock("dirt", 25)),
                pattern("Ancient Stone", "Ruins", now,
                        new PatternBlock("cracked_stone_bricks", 50),
                        new PatternBlock("stone_bricks", 30),
                        new PatternBlock("infested_stone_bricks", 20)),
                pattern("Nether Ruins", "Nether", now,
                        new PatternBlock("nether_bricks", 45),
                        new PatternBlock("cracked_nether_bricks", 35),
                        new PatternBlock("chiseled_nether_bricks", 20)));
    }

    private static PatternRecord pattern(String name, String category, Instant createdAt, PatternBlock... blocks) {
        return new PatternRecord(UUID.randomUUID(), name, category, List.of(blocks), null, createdAt);
    }
}
