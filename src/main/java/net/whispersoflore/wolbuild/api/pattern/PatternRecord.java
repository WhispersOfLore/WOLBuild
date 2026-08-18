package net.whispersoflore.wolbuild.api.pattern;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * A saved, reusable weighted-block pattern (docs/features/WorldEdit-Tools.md
 * "Pattern Library"). Stored in {@code patterns.yml}, not the SQL database
 * -- patterns are small, hand-curated, and meant to be readable/editable/
 * backed-up as plain configuration data, matching the task's explicit "do
 * not hard-code everything into Java" requirement.
 *
 * @param category free-form grouping label (e.g. "Castle", "Terrain"); never null, defaults to "General"
 */
public record PatternRecord(UUID id, String name, String category, List<PatternBlock> blocks,
                             UUID createdBy, Instant createdAt) {

    public PatternRecord {
        blocks = List.copyOf(blocks);
    }
}
