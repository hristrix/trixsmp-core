package net.trixsmp.menu.module;

import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.commands.HomeCommand;
import net.trixsmp.menu.homes.HomeManager;

public final class HomesModule implements Module {

    private HomeManager manager;

    @Override
    public void onEnable(TrixSMPPlugin plugin) {
        manager = new HomeManager(plugin);
        manager.load();

        plugin.registerCommand("sethome", new HomeCommand(plugin, "sethome"));
        plugin.registerCommand("home", new HomeCommand(plugin, "home"));
        plugin.registerCommand("delhome", new HomeCommand(plugin, "delhome"));
        plugin.registerCommand("homes", new HomeCommand(plugin, "homes"));
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.save();
        }
    }

    public HomeManager getManager() {
        return manager;
    }
}
