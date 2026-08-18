package net.whispersoflore.wolbuild.wand;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.wand.WandSettings;
import net.whispersoflore.wolbuild.core.ConfigManager;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

/**
 * The real {@link WandService} implementation (docs/features/WorldEdit-Tools.md
 * "Wand"). Settings live in {@link ConfigManager} (the {@code wand:} section
 * of config.yml, per docs/CONFIGURATION.md); this class only adds item
 * construction/recognition on top.
 */
public final class WandManager implements WandService {

    private static final String TAG_KEY = "wand";

    private final ConfigManager config;
    private final NamespacedKey tag;

    public WandManager(ConfigManager config, Plugin plugin) {
        this.config = config;
        this.tag = new NamespacedKey(plugin, TAG_KEY);
    }

    @Override
    public WandSettings settings() {
        return config.wand();
    }

    @Override
    public void updateSettings(WandSettings settings) {
        config.updateWand(settings);
    }

    @Override
    public ItemStack createWandItem() {
        Material material = Material.matchMaterial(config.wand().material());
        if (material == null) {
            material = Material.WOODEN_AXE;
        }
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("WOLBuild Wand", NamedTextColor.GOLD));
        meta.lore(List.of(
                Component.text("Left click: Position 1", NamedTextColor.GRAY),
                Component.text("Right click: Position 2", NamedTextColor.GRAY)));
        meta.getPersistentDataContainer().set(tag, PersistentDataType.BOOLEAN, true);
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public void giveWand(Player player) {
        player.getInventory().addItem(createWandItem());
    }

    @Override
    public boolean isWand(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return false;
        }
        Boolean flagged = item.getItemMeta().getPersistentDataContainer().get(tag, PersistentDataType.BOOLEAN);
        return Boolean.TRUE.equals(flagged);
    }
}
