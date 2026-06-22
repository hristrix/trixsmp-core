package net.trixsmp.menu.module;

import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.listeners.ChatVisibilityListener;
import net.trixsmp.menu.listeners.MessageScopeListener;
import net.trixsmp.menu.listeners.PvpToggleListener;
import net.trixsmp.menu.settings.SettingsManager;

public final class SettingsModule implements Module {

    private SettingsManager manager;

    @Override
    public void onEnable(TrixSMPPlugin plugin) {
        manager = new SettingsManager(plugin);
        manager.load();

        plugin.getServer().getPluginManager().registerEvents(new ChatVisibilityListener(plugin), plugin);
        plugin.getServer().getPluginManager().registerEvents(new MessageScopeListener(plugin), plugin);
        plugin.getServer().getPluginManager().registerEvents(new PvpToggleListener(plugin), plugin);
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.save();
        }
    }

    public SettingsManager getManager() {
        return manager;
    }
}
