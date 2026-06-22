package net.trixsmp.menu.api;

import net.trixsmp.menu.friends.FriendManager;
import net.trixsmp.menu.homes.HomeManager;
import net.trixsmp.menu.module.Module;
import net.trixsmp.menu.scoreboard.PlayerScoreboardManager;
import net.trixsmp.menu.settings.SettingsManager;
import net.trixsmp.menu.stats.StatsManager;

/**
 * Public entry point for other plugins to consume TrixSMP's services and extend it with
 * their own modules. Obtain an instance via Bukkit's {@code ServicesManager}:
 * <pre>{@code
 * TrixSMPApi api = Bukkit.getServicesManager().load(TrixSMPApi.class);
 * }</pre>
 */
public interface TrixSMPApi {

    HomeManager getHomeManager();

    FriendManager getFriendManager();

    SettingsManager getSettingsManager();

    StatsManager getStatsManager();

    PlayerScoreboardManager getScoreboardManager();

    /**
     * Registers a module owned by another plugin and immediately calls
     * {@link Module#onEnable}, wiring it into TrixSMP's lifecycle so
     * {@link Module#onDisable} is called automatically when TrixSMP shuts down.
     *
     * @param module the module to register, typically depending on TrixSMP's plugin jar
     *               for the {@link Module} and {@code TrixSMPPlugin} types
     */
    void registerModule(Module module);
}
