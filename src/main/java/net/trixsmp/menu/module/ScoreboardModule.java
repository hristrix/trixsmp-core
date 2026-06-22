package net.trixsmp.menu.module;

import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.listeners.ScoreboardListener;
import net.trixsmp.menu.scoreboard.PlayerScoreboardManager;

public final class ScoreboardModule implements Module {

    private static final long REFRESH_INTERVAL_TICKS = 20L;

    private PlayerScoreboardManager manager;

    @Override
    public void onEnable(TrixSMPPlugin plugin) {
        manager = new PlayerScoreboardManager(plugin);

        plugin.getServer().getPluginManager().registerEvents(new ScoreboardListener(plugin), plugin);

        plugin.getServer().getScheduler().runTaskTimer(plugin,
                manager::refreshOnline, REFRESH_INTERVAL_TICKS, REFRESH_INTERVAL_TICKS);
    }

    public PlayerScoreboardManager getManager() {
        return manager;
    }
}
