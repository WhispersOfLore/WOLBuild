package net.whispersoflore.wolbuild.pattern;

import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import net.whispersoflore.wolbuild.api.pattern.SavePatternRequest;
import net.whispersoflore.wolbuild.api.pattern.SavePatternResult;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatternManagerTest {

    private final UUID actorId = UUID.randomUUID();

    private PatternManager newManager() throws IOException {
        return new PatternManager(new PatternFileStore(Files.createTempDirectory("wolbuild-pattern-manager-test").toFile()));
    }

    @Test
    void constructingWithAnEmptyStoreSeedsDefaultPatterns() throws IOException {
        PatternManager manager = newManager();

        List<PatternRecord> patterns = manager.list();

        assertFalse(patterns.isEmpty());
        assertTrue(patterns.stream().anyMatch(p -> p.name().equals("Castle Wall")));
    }

    @Test
    void createAddsANewPatternWithNormalizedCategory() throws IOException {
        PatternManager manager = newManager();

        SavePatternResult result = manager.create(actorId,
                new SavePatternRequest("My Pattern", "  ", List.of(new PatternBlock("stone", 100))));

        assertTrue(result.success());
        assertEquals("General", result.pattern().category());
        assertTrue(manager.get(result.pattern().id()).isPresent());
    }

    @Test
    void createFailsWithBlankName() throws IOException {
        PatternManager manager = newManager();

        SavePatternResult result = manager.create(actorId,
                new SavePatternRequest("  ", "General", List.of(new PatternBlock("stone", 100))));

        assertFalse(result.success());
        assertEquals("invalid-name", result.reasonCode());
    }

    @Test
    void createFailsWithNoBlocks() throws IOException {
        PatternManager manager = newManager();

        SavePatternResult result = manager.create(actorId, new SavePatternRequest("Empty", "General", List.of()));

        assertFalse(result.success());
        assertEquals("no-blocks", result.reasonCode());
    }

    @Test
    void createFailsWithNonPositiveWeight() throws IOException {
        PatternManager manager = newManager();

        SavePatternResult result = manager.create(actorId,
                new SavePatternRequest("Bad", "General", List.of(new PatternBlock("stone", 0))));

        assertFalse(result.success());
        assertEquals("invalid-weight", result.reasonCode());
    }

    @Test
    void updateReplacesAnExistingPatternsBlocksAndName() throws IOException {
        PatternManager manager = newManager();
        UUID id = manager.create(actorId, new SavePatternRequest("Original", "General",
                List.of(new PatternBlock("stone", 100)))).pattern().id();

        SavePatternResult result = manager.update(id,
                new SavePatternRequest("Renamed", "Terrain", List.of(new PatternBlock("dirt", 100))));

        assertTrue(result.success());
        assertEquals("Renamed", result.pattern().name());
        assertEquals("Terrain", result.pattern().category());
        assertEquals(List.of(new PatternBlock("dirt", 100)), result.pattern().blocks());
    }

    @Test
    void updateFailsWhenPatternDoesNotExist() throws IOException {
        PatternManager manager = newManager();

        SavePatternResult result = manager.update(UUID.randomUUID(),
                new SavePatternRequest("X", "General", List.of(new PatternBlock("stone", 100))));

        assertFalse(result.success());
        assertEquals("not-found", result.reasonCode());
    }

    @Test
    void deleteRemovesAPattern() throws IOException {
        PatternManager manager = newManager();
        UUID id = manager.create(actorId, new SavePatternRequest("ToDelete", "General",
                List.of(new PatternBlock("stone", 100)))).pattern().id();

        boolean removed = manager.delete(id);

        assertTrue(removed);
        assertTrue(manager.get(id).isEmpty());
    }

    @Test
    void deleteReturnsFalseWhenPatternDoesNotExist() throws IOException {
        PatternManager manager = newManager();

        assertFalse(manager.delete(UUID.randomUUID()));
    }

    @Test
    void duplicateCreatesANewRecordWithTheSameBlocks() throws IOException {
        PatternManager manager = newManager();
        UUID id = manager.create(actorId, new SavePatternRequest("Original", "General",
                List.of(new PatternBlock("stone", 100)))).pattern().id();

        Optional<PatternRecord> copy = manager.duplicate(id, "Copy of Original");

        assertTrue(copy.isPresent());
        assertEquals("Copy of Original", copy.get().name());
        assertEquals(List.of(new PatternBlock("stone", 100)), copy.get().blocks());
        assertTrue(!copy.get().id().equals(id));
    }

    @Test
    void duplicateReturnsEmptyWhenSourceDoesNotExist() throws IOException {
        PatternManager manager = newManager();

        assertTrue(manager.duplicate(UUID.randomUUID(), "Copy").isEmpty());
    }

    @Test
    void asWorldEditInputReturnsBareBlockIdForASingleBlockPattern() throws IOException {
        PatternManager manager = newManager();
        UUID id = manager.create(actorId, new SavePatternRequest("Solo", "General",
                List.of(new PatternBlock("stone", 100)))).pattern().id();

        Optional<String> input = manager.asWorldEditInput(id);

        assertEquals(Optional.of("stone"), input);
    }

    @Test
    void asWorldEditInputComposesWeightedSyntaxForMultipleBlocks() throws IOException {
        PatternManager manager = newManager();
        UUID id = manager.create(actorId, new SavePatternRequest("Mix", "General",
                List.of(new PatternBlock("stone_bricks", 50), new PatternBlock("cobblestone", 50)))).pattern().id();

        Optional<String> input = manager.asWorldEditInput(id);

        assertEquals(Optional.of("50%stone_bricks,50%cobblestone"), input);
    }

    @Test
    void asWorldEditInputIsEmptyWhenPatternDoesNotExist() throws IOException {
        PatternManager manager = newManager();

        assertTrue(manager.asWorldEditInput(UUID.randomUUID()).isEmpty());
    }

    @Test
    void listByCategoryFiltersCaseInsensitively() throws IOException {
        PatternManager manager = newManager();
        manager.create(actorId, new SavePatternRequest("Wall", "Castle", List.of(new PatternBlock("stone", 100))));

        List<PatternRecord> matches = manager.listByCategory("castle");

        assertTrue(matches.stream().anyMatch(p -> p.name().equals("Wall")));
    }

    @Test
    void savedPatternsSurviveANewManagerInstanceAgainstTheSameStore() throws IOException {
        File dataFolder = Files.createTempDirectory("wolbuild-pattern-manager-restart-test").toFile();
        PatternManager first = new PatternManager(new PatternFileStore(dataFolder));
        first.create(actorId, new SavePatternRequest("Persisted", "General", List.of(new PatternBlock("stone", 100))));

        PatternManager second = new PatternManager(new PatternFileStore(dataFolder));

        assertTrue(second.list().stream().anyMatch(p -> p.name().equals("Persisted")));
    }
}
