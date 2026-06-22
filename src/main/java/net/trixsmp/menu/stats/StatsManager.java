package net.trixsmp.menu.stats;

import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class StatsManager {

    private final TrixSMPPlugin plugin;
    private final File file;
    private final Map<UUID, Long> blocksPlaced = new ConcurrentHashMap<>();
    private final Map<UUID, Long> blocksBroken = new ConcurrentHashMap<>();

    public StatsManager(TrixSMPPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "stats.yml");
    }

    public void load() {
        if (!file.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection playersSection = config.getConfigurationSection("players");
        if (playersSection == null) {
            return;
        }
        for (String uuidString : playersSection.getKeys(false)) {
            UUID uuid = UUID.fromString(uuidString);
            blocksPlaced.put(uuid, playersSection.getLong(uuidString + ".blocksPlaced", 0));
            blocksBroken.put(uuid, playersSection.getLong(uuidString + ".blocksBroken", 0));
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, Long> entry : blocksPlaced.entrySet()) {
            config.set("players." + entry.getKey() + ".blocksPlaced", entry.getValue());
        }
        for (Map.Entry<UUID, Long> entry : blocksBroken.entrySet()) {
            config.set("players." + entry.getKey() + ".blocksBroken", entry.getValue());
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save stats.yml", e);
        }
    }

    public long getBlocksPlaced(UUID player) {
        return blocksPlaced.getOrDefault(player, 0L);
    }

    public void incrementBlocksPlaced(UUID player) {
        blocksPlaced.merge(player, 1L, Long::sum);
    }

    public long getBlocksBroken(UUID player) {
        return blocksBroken.getOrDefault(player, 0L);
    }

    public void incrementBlocksBroken(UUID player) {
        blocksBroken.merge(player, 1L, Long::sum);
    }
}
