package net.whispersoflore.wolbuild.pattern;

import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import net.whispersoflore.wolbuild.api.pattern.PatternService;
import net.whispersoflore.wolbuild.api.pattern.SavePatternRequest;
import net.whispersoflore.wolbuild.api.pattern.SavePatternResult;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link PatternService} implementation (docs/features/WorldEdit-Tools.md
 * "Pattern Library"). Holds the library in memory, persisting the whole set
 * to {@link PatternFileStore} after every mutation -- pattern counts are
 * small and edits are rare (an admin/builder action, not a hot path), so a
 * simple synchronized read-modify-write is the right amount of engineering
 * for this data size, matching the "don't overbuild" guidance the rest of
 * this phase follows.
 */
public final class PatternManager implements PatternService {

    private final PatternFileStore store;
    private final Map<UUID, PatternRecord> patterns = new LinkedHashMap<>();

    public PatternManager(PatternFileStore store) {
        this.store = store;
        List<PatternRecord> loaded = store.loadAll();
        if (loaded.isEmpty()) {
            loaded = DefaultPatterns.seed();
            store.saveAll(loaded);
        }
        for (PatternRecord record : loaded) {
            patterns.put(record.id(), record);
        }
    }

    @Override
    public synchronized List<PatternRecord> list() {
        return List.copyOf(patterns.values());
    }

    @Override
    public synchronized List<PatternRecord> listByCategory(String category) {
        return patterns.values().stream()
                .filter(p -> p.category().equalsIgnoreCase(category))
                .toList();
    }

    @Override
    public synchronized Optional<PatternRecord> get(UUID patternId) {
        return Optional.ofNullable(patterns.get(patternId));
    }

    @Override
    public synchronized SavePatternResult create(UUID createdBy, SavePatternRequest request) {
        SavePatternResult invalid = validate(request);
        if (invalid != null) {
            return invalid;
        }
        PatternRecord record = new PatternRecord(UUID.randomUUID(), request.name(),
                request.category() != null && !request.category().isBlank() ? request.category() : "General",
                request.blocks(), createdBy, Instant.now());
        patterns.put(record.id(), record);
        persist();
        return SavePatternResult.success(record);
    }

    @Override
    public synchronized SavePatternResult update(UUID patternId, SavePatternRequest request) {
        PatternRecord existing = patterns.get(patternId);
        if (existing == null) {
            return SavePatternResult.failure("not-found", "Pattern not found.");
        }
        SavePatternResult invalid = validate(request);
        if (invalid != null) {
            return invalid;
        }
        PatternRecord updated = new PatternRecord(existing.id(), request.name(),
                request.category() != null && !request.category().isBlank() ? request.category() : "General",
                request.blocks(), existing.createdBy(), existing.createdAt());
        patterns.put(patternId, updated);
        persist();
        return SavePatternResult.success(updated);
    }

    @Override
    public synchronized boolean delete(UUID patternId) {
        boolean removed = patterns.remove(patternId) != null;
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public synchronized Optional<PatternRecord> duplicate(UUID patternId, String newName) {
        PatternRecord existing = patterns.get(patternId);
        if (existing == null) {
            return Optional.empty();
        }
        PatternRecord copy = new PatternRecord(UUID.randomUUID(), newName, existing.category(),
                existing.blocks(), existing.createdBy(), Instant.now());
        patterns.put(copy.id(), copy);
        persist();
        return Optional.of(copy);
    }

    @Override
    public synchronized Optional<String> asWorldEditInput(UUID patternId) {
        PatternRecord record = patterns.get(patternId);
        if (record == null || record.blocks().isEmpty()) {
            return Optional.empty();
        }
        if (record.blocks().size() == 1) {
            return Optional.of(record.blocks().get(0).blockId());
        }
        StringBuilder input = new StringBuilder();
        for (PatternBlock block : record.blocks()) {
            if (input.length() > 0) {
                input.append(',');
            }
            input.append(formatWeight(block.weight())).append('%').append(block.blockId());
        }
        return Optional.of(input.toString());
    }

    private void persist() {
        store.saveAll(new ArrayList<>(patterns.values()));
    }

    private static SavePatternResult validate(SavePatternRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            return SavePatternResult.failure("invalid-name", "Pattern name must not be blank.");
        }
        if (request.blocks() == null || request.blocks().isEmpty()) {
            return SavePatternResult.failure("no-blocks", "A pattern must have at least one block.");
        }
        for (PatternBlock block : request.blocks()) {
            if (block.blockId() == null || block.blockId().isBlank()) {
                return SavePatternResult.failure("invalid-block", "Every pattern block must have a block id.");
            }
            if (block.weight() <= 0) {
                return SavePatternResult.failure("invalid-weight", "Every pattern block weight must be positive.");
            }
        }
        return null;
    }

    private static String formatWeight(double weight) {
        if (weight == Math.floor(weight)) {
            return String.valueOf((long) weight);
        }
        return String.valueOf(weight);
    }
}
