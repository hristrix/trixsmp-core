package net.trixsmp.menu.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.friends.FriendManager;
import net.trixsmp.menu.settings.MessageScope;
import net.trixsmp.menu.settings.PlayerSettings;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class ChatVisibilityListener implements Listener {

    private final TrixSMPPlugin plugin;

    public ChatVisibilityListener(TrixSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        PlayerSettings settings = plugin.getSettingsManager().get(sender.getUniqueId());
        if (settings.isPublicChat()) {
            return;
        }

        MessageScope scope = settings.getPrivateMessagesScope();
        FriendManager friendManager = plugin.getFriendManager();
        event.viewers().removeIf(viewer -> {
            if (!(viewer instanceof Player viewerPlayer)) {
                return true;
            }
            if (viewerPlayer.getUniqueId().equals(sender.getUniqueId())) {
                return false;
            }
            return switch (scope) {
                case EVERYONE -> false;
                case OFF -> true;
                case FRIENDS_FOLLOWED -> !friendManager.isFollowing(viewerPlayer.getUniqueId(), sender.getUniqueId());
            };
        });
    }
}
