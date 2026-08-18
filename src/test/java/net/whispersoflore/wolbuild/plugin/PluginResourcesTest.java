package net.whispersoflore.wolbuild.plugin;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards against a broken plugin.yml/config.yml slipping in unnoticed --
 * both are hand-authored YAML with no compiler to catch mistakes.
 */
class PluginResourcesTest {

    private static File resource(String resourceName) {
        File file = new File("src/main/resources/" + resourceName);
        assertTrue(file.isFile(), resourceName + " should exist");
        return file;
    }

    private static YamlConfiguration load(String resourceName) {
        return YamlConfiguration.loadConfiguration(resource(resourceName));
    }

    /**
     * Loads via raw SnakeYAML rather than Bukkit's YamlConfiguration.
     * Permission node names contain dots ("wolbuild.assets.view"), and
     * YamlConfiguration's ConfigurationSection always treats '.' as a path
     * separator -- even for keys loaded straight from file -- which would
     * misread a flat permissions map as a nested tree. Paper's real
     * plugin.yml permission loader reads the same raw map this does, not
     * through ConfigurationSection, so this mirrors production parsing.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> rawPermissions() throws IOException {
        try (FileReader reader = new FileReader(resource("plugin.yml"))) {
            Map<String, Object> root = new Yaml().load(reader);
            return (Map<String, Object>) root.get("permissions");
        }
    }

    @Test
    void pluginYmlParsesAndDeclaresTheWolbuildCommand() {
        YamlConfiguration yaml = load("plugin.yml");

        assertEquals("WOLBuild", yaml.getString("name"));
        assertEquals("net.whispersoflore.wolbuild.WOLBuild", yaml.getString("main"));
        assertTrue(yaml.getStringList("softdepend").containsAll(java.util.List.of("WorldEdit", "LuckPerms")));
        assertTrue(yaml.isConfigurationSection("commands.wolbuild"));
    }

    @Test
    void pluginYmlDeclaresEveryPermissionFromThePermissionsDoc() throws IOException {
        Map<String, Object> permissions = rawPermissions();

        // docs/PERMISSIONS.md's 28-node table (22 plus 6 added by the WorldEdit
        // Tools phase: tools.set/replace, patterns.view/manage, wand.use/manage)
        // plus the wolbuild.* wildcard parent.
        assertEquals(29, permissions.size());
        assertTrue(permissions.containsKey("wolbuild.*"));
        assertTrue(permissions.containsKey("wolbuild.builder.mode"));
        assertTrue(permissions.containsKey("wolbuild.schematics.manage"));
        assertTrue(permissions.containsKey("wolbuild.tools.set"));
        assertTrue(permissions.containsKey("wolbuild.tools.replace"));
        assertTrue(permissions.containsKey("wolbuild.patterns.view"));
        assertTrue(permissions.containsKey("wolbuild.patterns.manage"));
        assertTrue(permissions.containsKey("wolbuild.wand.use"));
        assertTrue(permissions.containsKey("wolbuild.wand.manage"));
    }

    @Test
    void configYmlParsesWithSafeDefaults() {
        YamlConfiguration yaml = load("config.yml");

        assertFalse(yaml.getBoolean("core.debug"));
        assertEquals("en_US", yaml.getString("core.language"));
        assertEquals("sqlite", yaml.getString("database.type"));
        assertEquals("wolbuild.db", yaml.getString("database.file"));
    }
}
