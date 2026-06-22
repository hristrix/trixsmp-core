package net.trixsmp.menu.settings;

import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class SettingsManager {

    private final TrixSMPPlugin plugin;
    private final File file;
    private final Map<UUID, PlayerSettings> settings = new ConcurrentHashMap<>();
    private final Map<UUID, String> expandedGroup = new ConcurrentHashMap<>();

    public SettingsManager(TrixSMPPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "settings.yml");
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
            ConfigurationSection section = playersSection.getConfigurationSection(uuidString);
            PlayerSettings player = new PlayerSettings();
            player.setPublicChat(section.getBoolean("publicChat", true));
            player.setPrivateMessagesScope(readScope(section, "privateMessages", MessageScope.FRIENDS_FOLLOWED));
            player.setServerMessages(section.getBoolean("serverMessages", true));
            player.setDeathMessagesScope(readScope(section, "deathMessages", MessageScope.FRIENDS_FOLLOWED));
            player.setAdvancementMessagesScope(readScope(section, "advancementMessages", MessageScope.FRIENDS_FOLLOWED));
            player.setJoinLeaveMessagesScope(readScope(section, "joinLeaveMessages", MessageScope.FRIENDS_FOLLOWED));
            player.setPvp(section.getBoolean("pvp", true));
            player.setScoreboardEnabled(section.getBoolean("scoreboardEnabled", true));
            player.setScoreboardShowMoney(section.getBoolean("scoreboardShowMoney", true));
            player.setScoreboardShowShards(section.getBoolean("scoreboardShowShards", true));
            player.setScoreboardShowKills(section.getBoolean("scoreboardShowKills", true));
            player.setScoreboardShowDeaths(section.getBoolean("scoreboardShowDeaths", true));
            player.setScoreboardShowPlaytime(section.getBoolean("scoreboardShowPlaytime", true));
            settings.put(UUID.fromString(uuidString), player);
        }
    }

    private static MessageScope readScope(ConfigurationSection section, String key, MessageScope fallback) {
        String raw = section.getString(key);
        if (raw == null) {
            return fallback;
        }
        try {
            return MessageScope.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, PlayerSettings> entry : settings.entrySet()) {
            String base = "players." + entry.getKey() + ".";
            PlayerSettings player = entry.getValue();
            config.set(base + "publicChat", player.isPublicChat());
            config.set(base + "privateMessages", player.getPrivateMessagesScope().name());
            config.set(base + "serverMessages", player.isServerMessages());
            config.set(base + "deathMessages", player.getDeathMessagesScope().name());
            config.set(base + "advancementMessages", player.getAdvancementMessagesScope().name());
            config.set(base + "joinLeaveMessages", player.getJoinLeaveMessagesScope().name());
            config.set(base + "pvp", player.isPvp());
            config.set(base + "scoreboardEnabled", player.isScoreboardEnabled());
            config.set(base + "scoreboardShowMoney", player.isScoreboardShowMoney());
            config.set(base + "scoreboardShowShards", player.isScoreboardShowShards());
            config.set(base + "scoreboardShowKills", player.isScoreboardShowKills());
            config.set(base + "scoreboardShowDeaths", player.isScoreboardShowDeaths());
            config.set(base + "scoreboardShowPlaytime", player.isScoreboardShowPlaytime());
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save settings.yml", e);
        }
    }

    public PlayerSettings get(UUID player) {
        return settings.computeIfAbsent(player, k -> new PlayerSettings());
    }

    public String getExpandedGroup(UUID player) {
        return expandedGroup.get(player);
    }

    public void setExpandedGroup(UUID player, String group) {
        if (group == null) {
            expandedGroup.remove(player);
        } else {
            expandedGroup.put(player, group);
        }
    }
}
