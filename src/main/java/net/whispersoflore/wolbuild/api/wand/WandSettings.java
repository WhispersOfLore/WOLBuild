package net.whispersoflore.wolbuild.api.wand;

/**
 * Configurable behavior of WOLBuild's own selection wand
 * (docs/features/WorldEdit-Tools.md "Wand"). Deliberately separate from
 * WorldEdit's own default wand item -- {@code material} is a Bukkit
 * {@code Material} name WOLBuild's own {@code PlayerInteractEvent} listener
 * recognizes, so left/right click behavior, permission gating, and visual
 * feedback stay under WOLBuild's control rather than WorldEdit's tool
 * binding. Left click always sets position 1, right click always sets
 * position 2 (WorldEdit's own convention) -- a configurable click mapping
 * is a documented future extension point, not built this phase.
 */
public record WandSettings(String material, boolean showSelection, boolean showCoordinates) {

    public static final String DEFAULT_MATERIAL = "WOODEN_AXE";

    public static WandSettings defaults() {
        return new WandSettings(DEFAULT_MATERIAL, true, true);
    }
}
