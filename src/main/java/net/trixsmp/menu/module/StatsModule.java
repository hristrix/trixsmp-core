package net.trixsmp.menu.module;

import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.listeners.BlockBreakListener;
import net.trixsmp.menu.listeners.BlockPlaceListener;
import net.trixsmp.menu.stats.StatsManager;

public final class StatsModule implements Module {

    private static final long SAVE_INTERVAL_TICKS = 5L * 60L * 20L;

    private StatsManager manager;

    @Override
    public void onEnable(TrixSMPPlugin plugin) {
        manager = new StatsManager(plugin);
        manager.load();

        plugin.getServer().getPluginManager().registerEvents(new BlockPlaceListener(plugin), plugin);
        plugin.getServer().getPluginManager().registerEvents(new BlockBreakListener(plugin), plugin);

        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin,
                manager::save, SAVE_INTERVAL_TICKS, SAVE_INTERVAL_TICKS);
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.save();
        }
    }

    public StatsManager getManager() {
        return manager;
    }
}
