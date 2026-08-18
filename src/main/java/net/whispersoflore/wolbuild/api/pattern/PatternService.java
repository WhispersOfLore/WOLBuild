package net.whispersoflore.wolbuild.api.pattern;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Native WOLBuild pattern library (docs/features/WorldEdit-Tools.md
 * "Pattern Library") -- a GUI-first replacement for hand-typed WorldEdit
 * pattern strings, not a competing pattern engine. {@link #asWorldEditInput}
 * is the only bridge to WorldEdit: it composes a saved pattern's weighted
 * blocks into WorldEdit's own pattern syntax, which {@link
 * net.whispersoflore.wolbuild.api.worldedit.WorldEditService#setBlocks}/
 * {@code #replaceBlocks} then parse exactly as if a player had typed it
 * themselves. WOLBuild never re-implements weighted block selection.
 */
public interface PatternService {

    List<PatternRecord> list();

    List<PatternRecord> listByCategory(String category);

    Optional<PatternRecord> get(UUID patternId);

    SavePatternResult create(UUID createdBy, SavePatternRequest request);

    SavePatternResult update(UUID patternId, SavePatternRequest request);

    boolean delete(UUID patternId);

    Optional<PatternRecord> duplicate(UUID patternId, String newName);

    /** Composes {@code patternId}'s blocks into WorldEdit pattern syntax, or empty if not found or the pattern has no blocks. */
    Optional<String> asWorldEditInput(UUID patternId);
}
