package net.trixsmp.menu.listeners;

import net.kyori.adventure.text.Component;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.friends.FriendManager;
import net.trixsmp.menu.settings.MessageScope;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class MessageScopeListener implements Listener {

    private final TrixSMPPlugin plugin;

    public MessageScopeListener(TrixSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Component message = event.deathMessage();
        if (message == null) {
            return;
        }
        event.deathMessage(null);
        Player victim = event.getPlayer();
        broadcastFiltered(victim, message, plugin.getSettingsManager().get(victim.getUniqueId()).getDeathMessagesScope());
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        Component message = event.message();
        if (message == null) {
            return;
        }
        event.message(null);
        Player player = event.getPlayer();
        broadcastFiltered(player, message, plugin.getSettingsManager().get(player.getUniqueId()).getAdvancementMessagesScope());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Component message = event.joinMessage();
        if (message == null) {
            return;
        }
        event.joinMessage(null);
        Player player = event.getPlayer();
        broadcastFiltered(player, message, plugin.getSettingsManager().get(player.getUniqueId()).getJoinLeaveMessagesScope());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Component message = event.quitMessage();
        if (message == null) {
            return;
        }
        event.quitMessage(null);
        Player player = event.getPlayer();
        broadcastFiltered(player, message, plugin.getSettingsManager().get(player.getUniqueId()).getJoinLeaveMessagesScope());
    }

    private void broadcastFiltered(Player subject, Component message, MessageScope scope) {
        FriendManager friendManager = plugin.getFriendManager();
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            boolean visible = viewer.getUniqueId().equals(subject.getUniqueId())
                    || scope == MessageScope.EVERYONE
                    || (scope == MessageScope.FRIENDS_FOLLOWED && friendManager.isFollowing(viewer.getUniqueId(), subject.getUniqueId()));
            if (visible) {
                viewer.sendMessage(message);
            }
        }
    }
}
