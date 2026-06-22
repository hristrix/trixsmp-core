package net.trixsmp.menu.friends;

import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class FriendManager {

    private final TrixSMPPlugin plugin;
    private final File file;
    private final Map<UUID, Set<UUID>> following = new ConcurrentHashMap<>();
    private final Map<UUID, Map<UUID, FriendPermissions>> permissions = new ConcurrentHashMap<>();

    public FriendManager(TrixSMPPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "friends.yml");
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
            Set<UUID> followed = new LinkedHashSet<>();
            for (String followedUuid : playerSection.getStringList("following")) {
                followed.add(UUID.fromString(followedUuid));
            }
            following.put(uuid, followed);

            ConfigurationSection permsSection = playerSection.getConfigurationSection("permissions");
            if (permsSection != null) {
                Map<UUID, FriendPermissions> ownerPerms = new ConcurrentHashMap<>();
                for (String friendUuid : permsSection.getKeys(false)) {
                    ConfigurationSection friendSection = permsSection.getConfigurationSection(friendUuid);
                    FriendPermissions perms = new FriendPermissions();
                    perms.setSeeActivity(friendSection.getBoolean("seeActivity", true));
                    perms.setSeeTransactions(friendSection.getBoolean("seeTransactions", true));
                    perms.setCanMessage(friendSection.getBoolean("canMessage", true));
                    perms.setCanTeleportRequest(friendSection.getBoolean("canTeleportRequest", true));
                    perms.setAutoAcceptTpa(friendSection.getBoolean("autoAcceptTpa", true));
                    perms.setCanPayYou(friendSection.getBoolean("canPayYou", true));
                    ownerPerms.put(UUID.fromString(friendUuid), perms);
                }
                permissions.put(uuid, ownerPerms);
            }
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, Set<UUID>> entry : following.entrySet()) {
            if (entry.getValue().isEmpty()) {
                continue;
            }
            config.set("players." + entry.getKey() + ".following",
                    entry.getValue().stream().map(UUID::toString).toList());
        }
        for (Map.Entry<UUID, Map<UUID, FriendPermissions>> ownerEntry : permissions.entrySet()) {
            for (Map.Entry<UUID, FriendPermissions> friendEntry : ownerEntry.getValue().entrySet()) {
                String base = "players." + ownerEntry.getKey() + ".permissions." + friendEntry.getKey() + ".";
                FriendPermissions perms = friendEntry.getValue();
                config.set(base + "seeActivity", perms.isSeeActivity());
                config.set(base + "seeTransactions", perms.isSeeTransactions());
                config.set(base + "canMessage", perms.isCanMessage());
                config.set(base + "canTeleportRequest", perms.isCanTeleportRequest());
                config.set(base + "autoAcceptTpa", perms.isAutoAcceptTpa());
                config.set(base + "canPayYou", perms.isCanPayYou());
            }
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save friends.yml", e);
        }
    }

    public Set<UUID> getFollowing(UUID player) {
        return following.computeIfAbsent(player, k -> new LinkedHashSet<>());
    }

    public boolean isFollowing(UUID follower, UUID target) {
        return getFollowing(follower).contains(target);
    }

    public boolean follow(UUID follower, UUID target) {
        if (follower.equals(target)) {
            return false;
        }
        boolean added = getFollowing(follower).add(target);
        if (added) {
            save();
        }
        return added;
    }

    public boolean unfollow(UUID follower, UUID target) {
        boolean removed = getFollowing(follower).remove(target);
        if (removed) {
            save();
        }
        return removed;
    }

    public Set<UUID> getFollowers(UUID player) {
        Set<UUID> followers = new LinkedHashSet<>();
        for (Map.Entry<UUID, Set<UUID>> entry : following.entrySet()) {
            if (entry.getValue().contains(player)) {
                followers.add(entry.getKey());
            }
        }
        return followers;
    }

    public Set<UUID> getFriends(UUID player) {
        Set<UUID> friends = new LinkedHashSet<>(getFollowing(player));
        friends.retainAll(getFollowers(player));
        return friends;
    }

    public FriendPermissions getPermissions(UUID owner, UUID friend) {
        return permissions.computeIfAbsent(owner, k -> new ConcurrentHashMap<>())
                .computeIfAbsent(friend, k -> new FriendPermissions());
    }
}
