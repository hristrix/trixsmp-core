package net.trixsmp.menu.module;

import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.friends.FriendManager;

public final class FriendsModule implements Module {

    private FriendManager manager;

    @Override
    public void onEnable(TrixSMPPlugin plugin) {
        manager = new FriendManager(plugin);
        manager.load();
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.save();
        }
    }

    public FriendManager getManager() {
        return manager;
    }
}
