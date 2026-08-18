package net.whispersoflore.wolbuild.wand;

import net.whispersoflore.wolbuild.api.wand.WandSettings;
import net.whispersoflore.wolbuild.core.ConfigManager;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link WandManager#createWandItem()} and the success path of {@link WandManager#isWand}
 * aren't covered here -- both need to construct a real {@code ItemStack}
 * ({@code ItemStack.empty()}/{@code getItemMeta()}), which need a live
 * Paper server ({@code Bukkit.setServer(mock)} itself throws); same
 * documented gap {@code BuilderMenuTest} already has for {@code MainMenu.button()}.
 * Everything reachable without constructing a real item is covered:
 * settings delegation and the null/air fast-path of {@code isWand} (using a
 * mocked {@code ItemStack} for the air case, since only {@code getType()}
 * is read before the fast-path returns).
 */
@ExtendWith(MockitoExtension.class)
class WandManagerTest {

    @Mock
    private ConfigManager config;
    @Mock
    private Plugin plugin;

    private WandManager manager;

    private WandManager newManager() {
        when(plugin.namespace()).thenReturn("wolbuild");
        return new WandManager(config, plugin);
    }

    @Test
    void settingsDelegatesToConfigManager() {
        manager = newManager();
        WandSettings settings = new WandSettings("STICK", false, true);
        when(config.wand()).thenReturn(settings);

        assertEquals(settings, manager.settings());
    }

    @Test
    void updateSettingsDelegatesToConfigManager() {
        manager = newManager();
        WandSettings settings = new WandSettings("BLAZE_ROD", true, false);

        manager.updateSettings(settings);

        verify(config).updateWand(settings);
    }

    @Test
    void isWandIsFalseForNull() {
        manager = newManager();

        assertFalse(manager.isWand(null));
    }

    @Test
    void isWandIsFalseForAnAirItem() {
        manager = newManager();
        ItemStack air = mock(ItemStack.class);
        when(air.getType()).thenReturn(Material.AIR);

        assertFalse(manager.isWand(air));
    }
}
