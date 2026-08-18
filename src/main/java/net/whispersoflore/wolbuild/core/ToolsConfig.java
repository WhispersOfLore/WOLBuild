package net.whispersoflore.wolbuild.core;

/**
 * Typed view of the {@code tools:} section of config.yml
 * (docs/features/WorldEdit-Tools.md "Safety"). {@code maxOperationVolume}
 * is a synchronous-execution safety net for {@code SET_BLOCKS}/{@code REPLACE_BLOCKS}
 * (docs/PRODUCT_REQUIREMENTS.md item 13): a hard block-count cap enforced
 * before the operation runs, not a full async job queue -- that remains a
 * later-phase concern (see docs/ROADMAP.md Phase D). A fresh installation
 * gets a conservative default rather than an unbounded one.
 */
public record ToolsConfig(long maxOperationVolume) {

    public static final long DEFAULT_MAX_OPERATION_VOLUME = 250_000L;

    public static ToolsConfig defaults() {
        return new ToolsConfig(DEFAULT_MAX_OPERATION_VOLUME);
    }
}
