package net.whispersoflore.wolbuild.api.pattern;

import java.util.List;

/**
 * Input to {@link PatternService#create}/{@link PatternService#update}. Free-text
 * name/category/block entry only exists through {@code /wolbuild patterns}
 * (no chat/anvil text-capture exists anywhere in WOLBuild's GUI yet, same
 * limitation {@code SchematicMenu} documents for schematic naming) -- the
 * GUI itself only browses, applies, duplicates, and deletes patterns built
 * this way.
 */
public record SavePatternRequest(String name, String category, List<PatternBlock> blocks) {
}
