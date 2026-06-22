package net.trixsmp.menu;

import net.trixsmp.menu.api.TrixSMPApi;
import net.trixsmp.menu.friends.FriendManager;
import net.trixsmp.menu.homes.HomeManager;
import net.trixsmp.menu.module.FriendsModule;
import net.trixsmp.menu.module.HomesModule;
import net.trixsmp.menu.module.MenuModule;
import net.trixsmp.menu.module.Module;
import net.trixsmp.menu.module.ScoreboardModule;
import net.trixsmp.menu.module.SettingsModule;
import net.trixsmp.menu.module.StatsModule;
import net.trixsmp.menu.scoreboard.PlayerScoreboardManager;
import net.trixsmp.menu.settings.SettingsManager;
import net.trixsmp.menu.stats.StatsManager;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;

public final class TrixSMPPlugin extends JavaPlugin implements TrixSMPApi {

    private final List<Module> modules = new ArrayList<>();

    private HomesModule homesModule;
    private FriendsModule friendsModule;
    private SettingsModule settingsModule;
    private StatsModule statsModule;
    private ScoreboardModule scoreboardModule;

    @Override
    public void onEnable() {
        preloadAllClasses();

        homesModule = enableModule(new HomesModule());
        friendsModule = enableModule(new FriendsModule());
        settingsModule = enableModule(new SettingsModule());
        statsModule = enableModule(new StatsModule());
        scoreboardModule = enableModule(new ScoreboardModule());
        enableModule(new MenuModule());

        getServer().getServicesManager().register(TrixSMPApi.class, this, this, ServicePriority.Normal);
    }

    private <T extends Module> T enableModule(T module) {
        module.onEnable(this);
        modules.add(module);
        return module;
    }

    @Override
    public void registerModule(Module module) {
        enableModule(module);
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        for (Module module : modules) {
            module.onDisable();
        }
    }

    @Override
    public HomeManager getHomeManager() {
        return homesModule.getManager();
    }

    @Override
    public FriendManager getFriendManager() {
        return friendsModule.getManager();
    }

    @Override
    public SettingsManager getSettingsManager() {
        return settingsModule.getManager();
    }

    @Override
    public StatsManager getStatsManager() {
        return statsModule.getManager();
    }

    @Override
    public PlayerScoreboardManager getScoreboardManager() {
        return scoreboardModule.getManager();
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
