package net.whispersoflore.wolbuild.pattern;

import net.whispersoflore.wolbuild.api.pattern.PatternBlock;
import net.whispersoflore.wolbuild.api.pattern.PatternRecord;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reads/writes {@code patterns.yml} (docs/features/WorldEdit-Tools.md
 * "Pattern Library": "stored in configuration/data files so they survive
 * restarts and can be backed up"). Deliberately its own small file rather
 * than a section of the general {@code config.yml} -- patterns are
 * user-curated data records, not plugin settings, and grow independently
 * of them. Not a SQL repository like {@code storage/*Repository} -- pattern
 * counts are small and the format is meant to stay hand-editable.
 */
public final class PatternFileStore {

    private final File file;

    public PatternFileStore(File dataFolder) {
        this.file = new File(dataFolder, "patterns.yml");
    }

    public List<PatternRecord> loadAll() {
        if (!file.exists()) {
            return List.of();
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("patterns");
        if (root == null) {
            return List.of();
        }
        List<PatternRecord> records = new ArrayList<>();
        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            records.add(readRecord(UUID.fromString(key), section));
        }
        return records;
    }

    public void saveAll(List<PatternRecord> patterns) {
        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection root = yaml.createSection("patterns");
        for (PatternRecord record : patterns) {
            writeRecord(root.createSection(record.id().toString()), record);
        }
        try {
            file.getParentFile().mkdirs();
            yaml.save(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save patterns.yml", e);
        }
    }

    private static PatternRecord readRecord(UUID id, ConfigurationSection section) {
        String name = section.getString("name", id.toString());
        String category = section.getString("category", "General");
        String createdByRaw = section.getString("createdBy");
        UUID createdBy = createdByRaw != null ? UUID.fromString(createdByRaw) : null;
        Instant createdAt = Instant.ofEpochMilli(section.getLong("createdAt", 0L));

        List<PatternBlock> blocks = new ArrayList<>();
        List<Map<?, ?>> blockMaps = section.getMapList("blocks");
        for (Map<?, ?> map : blockMaps) {
            Object blockId = map.get("block");
            Object weight = map.get("weight");
            if (blockId != null && weight instanceof Number number) {
                blocks.add(new PatternBlock(blockId.toString(), number.doubleValue()));
            }
        }
        return new PatternRecord(id, name, category, blocks, createdBy, createdAt);
    }

    private static void writeRecord(ConfigurationSection section, PatternRecord record) {
        section.set("name", record.name());
        section.set("category", record.category());
        section.set("createdBy", record.createdBy() != null ? record.createdBy().toString() : null);
        section.set("createdAt", record.createdAt().toEpochMilli());

        List<Map<String, Object>> blockMaps = new ArrayList<>();
        for (PatternBlock block : record.blocks()) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("block", block.blockId());
            map.put("weight", block.weight());
            blockMaps.add(map);
        }
        section.set("blocks", blockMaps);
    }
}
