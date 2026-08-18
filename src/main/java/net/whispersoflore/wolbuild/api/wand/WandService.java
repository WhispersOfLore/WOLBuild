package net.whispersoflore.wolbuild.api.wand;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * WOLBuild's own configurable selection wand (docs/features/WorldEdit-Tools.md
 * "Wand"). Deliberately independent of WorldEdit's own wand tool binding --
 * {@link #isWand} recognizes an item by a WOLBuild-owned persistent-data
 * tag, not material alone, so re-skinning the wand never collides with a
 * player's own identically-typed item.
 */
public interface WandService {

    WandSettings settings();

    /** Persists new settings (docs/CONFIGURATION.md-style validation happens in {@code ConfigManager}). */
    void updateSettings(WandSettings settings);

    /** Builds a fresh wand item stack matching the current settings. */
    ItemStack createWandItem();

    /** Gives {@code player} a fresh wand item. */
    void giveWand(Player player);

    /** True only for an item WOLBuild itself tagged as a wand -- never a material-only guess. */
    boolean isWand(ItemStack item);
}
