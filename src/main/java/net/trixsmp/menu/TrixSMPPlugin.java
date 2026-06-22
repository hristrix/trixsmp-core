package net.trixsmp.menu;

import net.trixsmp.menu.commands.HomeCommand;
import net.trixsmp.menu.commands.MenuCommand;
import net.trixsmp.menu.friends.FriendManager;
import net.trixsmp.menu.homes.HomeManager;
import net.trixsmp.menu.listeners.BlockBreakListener;
import net.trixsmp.menu.listeners.BlockPlaceListener;
import net.trixsmp.menu.listeners.ChatVisibilityListener;
import net.trixsmp.menu.listeners.MessageScopeListener;
import net.trixsmp.menu.listeners.PvpToggleListener;
import net.trixsmp.menu.listeners.ScoreboardListener;
import net.trixsmp.menu.scoreboard.PlayerScoreboardManager;
import net.trixsmp.menu.settings.SettingsManager;
import net.trixsmp.menu.stats.StatsManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;

public final class TrixSMPPlugin extends JavaPlugin {

    private static final long STATS_SAVE_INTERVAL_TICKS = 5L * 60L * 20L;
    private static final long SCOREBOARD_REFRESH_INTERVAL_TICKS = 20L;

    private HomeManager homeManager;
    private FriendManager friendManager;
    private SettingsManager settingsManager;
    private StatsManager statsManager;
    private PlayerScoreboardManager scoreboardManager;

    @Override
    public void onEnable() {
        this.homeManager = new HomeManager(this);
        this.homeManager.load();

        this.friendManager = new FriendManager(this);
        this.friendManager.load();

        this.settingsManager = new SettingsManager(this);
        this.settingsManager.load();

        this.statsManager = new StatsManager(this);
        this.statsManager.load();

        this.scoreboardManager = new PlayerScoreboardManager(this);

        preloadAllClasses();

        getServer().getPluginManager().registerEvents(new ChatVisibilityListener(this), this);
        getServer().getPluginManager().registerEvents(new MessageScopeListener(this), this);
        getServer().getPluginManager().registerEvents(new PvpToggleListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new ScoreboardListener(this), this);

        getServer().getScheduler().runTaskTimerAsynchronously(this,
                statsManager::save, STATS_SAVE_INTERVAL_TICKS, STATS_SAVE_INTERVAL_TICKS);
        getServer().getScheduler().runTaskTimer(this,
                scoreboardManager::refreshOnline, SCOREBOARD_REFRESH_INTERVAL_TICKS, SCOREBOARD_REFRESH_INTERVAL_TICKS);

        registerCommand("menu", new MenuCommand());
        registerCommand("sethome", new HomeCommand(this, "sethome"));
        registerCommand("home", new HomeCommand(this, "home"));
        registerCommand("delhome", new HomeCommand(this, "delhome"));
        registerCommand("homes", new HomeCommand(this, "homes"));
    }

    @Override
    public void onDisable() {
        if (homeManager != null) {
            homeManager.save();
        }
        if (friendManager != null) {
            friendManager.save();
        }
        if (settingsManager != null) {
            settingsManager.save();
        }
        if (statsManager != null) {
            statsManager.save();
        }
    }

    public HomeManager getHomeManager() {
        return homeManager;
    }

    public FriendManager getFriendManager() {
        return friendManager;
    }

    public SettingsManager getSettingsManager() {
        return settingsManager;
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public PlayerScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    /**
     * Classes only referenced from inside lambda bodies (e.g. dialog button click
     * callbacks) aren't loaded by the JVM until first clicked. Paper closes the
     * plugin jar's file handle shortly after loading, so a class load that late
     * fails. Force-load every class in our own jar now, while it's still open.
     */
    private void preloadAllClasses() {
        File jarFile;
        try {
            jarFile = new File(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            getLogger().log(Level.SEVERE, "Failed to locate plugin jar for class preloading", e);
            return;
        }

        ClassLoader loader = getClassLoader();
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                String entryName = entries.nextElement().getName();
                if (!entryName.endsWith(".class") || entryName.contains("module-info")) {
                    continue;
                }
                String className = entryName.substring(0, entryName.length() - ".class".length()).replace('/', '.');
                try {
                    Class.forName(className, true, loader);
                } catch (Throwable t) {
                    getLogger().log(Level.WARNING, "Failed to preload " + className, t);
                }
            }
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Failed to open plugin jar for class preloading", e);
        }
    }
}
