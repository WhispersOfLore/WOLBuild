package net.whispersoflore.wolbuild.api.worldedit;

/**
 * Provider-neutral block coordinate (docs/api/Plugin-Hooks.md: "Capability
 * requests and results use provider-neutral types"). Never carries a
 * WorldEdit {@code BlockVector3} -- callers outside the {@code integrations}
 * package must never see a WorldEdit type.
 */
public record BlockPosition(String world, int x, int y, int z) {
}
