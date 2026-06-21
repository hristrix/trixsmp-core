package net.trixsmp.menu.homes;

import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public final class HomeManager {

    public static final int MAX_HOMES = 9;
    public static final int DEFAULT_UNLOCKED_HOMES = 3;

    private final TrixSMPPlugin plugin;
    private final File file;
    private final Map<UUID, Map<String, Home>> homes = new LinkedHashMap<>();

    public HomeManager(TrixSMPPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "homes.yml");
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
            ConfigurationSection playerSection = playersSection.getConfigurationSection(uuidString);
            Map<String, Home> playerHomes = new LinkedHashMap<>();
            for (String homeName : playerSection.getKeys(false)) {
                ConfigurationSection homeSection = playerSection.getConfigurationSection(homeName);
                playerHomes.put(homeName, Home.readFrom(homeName, homeSection));
            }
            homes.put(uuid, playerHomes);
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, Map<String, Home>> entry : homes.entrySet()) {
            String base = "players." + entry.getKey();
            for (Home home : entry.getValue().values()) {
                home.writeTo(config.createSection(base + "." + home.name()));
            }
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save homes.yml", e);
        }
    }

    public Map<String, Home> getHomes(UUID player) {
        return homes.computeIfAbsent(player, k -> new LinkedHashMap<>());
    }

    /**
     * Number of home slots this player has unlocked, out of {@link #MAX_HOMES}.
     * Defaults to {@link #DEFAULT_UNLOCKED_HOMES}; granted higher via
     * {@code trixsmp.homes.<n>} permission nodes (n from 4 to {@link #MAX_HOMES}).
     */
    public int unlockedSlots(Permissible permissible) {
        for (int n = MAX_HOMES; n > DEFAULT_UNLOCKED_HOMES; n--) {
            if (permissible.hasPermission("trixsmp.homes." + n)) {
                return n;
            }
        }
        return DEFAULT_UNLOCKED_HOMES;
    }

    public int unlockedSlots(Player player) {
        return unlockedSlots((Permissible) player);
    }

    public boolean setHome(UUID player, Home home) {
        Map<String, Home> playerHomes = getHomes(player);
        if (!playerHomes.containsKey(home.name()) && playerHomes.size() >= MAX_HOMES) {
            return false;
        }
        playerHomes.put(home.name(), home);
        save();
        return true;
    }

    public boolean deleteHome(UUID player, String name) {
        Map<String, Home> playerHomes = getHomes(player);
        boolean removed = playerHomes.remove(name) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    public boolean renameHome(UUID player, String oldName, String newName) {
        Map<String, Home> playerHomes = getHomes(player);
        if (!playerHomes.containsKey(oldName) || playerHomes.containsKey(newName)) {
            return false;
        }
        // Rebuild in place rather than remove+put, which would move the
        // renamed entry to the end of the (insertion-ordered) map.
        Map<String, Home> reordered = new LinkedHashMap<>();
        for (Map.Entry<String, Home> entry : playerHomes.entrySet()) {
            if (entry.getKey().equals(oldName)) {
                reordered.put(newName, entry.getValue().withName(newName));
            } else {
                reordered.put(entry.getKey(), entry.getValue());
            }
        }
        homes.put(player, reordered);
        save();
        return true;
    }

    public boolean changeIcon(UUID player, String name, org.bukkit.Material icon) {
        Map<String, Home> playerHomes = getHomes(player);
        Home home = playerHomes.get(name);
        if (home == null) {
            return false;
        }
        playerHomes.put(name, home.withIcon(icon));
        save();
        return true;
    }
}
