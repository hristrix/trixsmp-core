package net.trixsmp.menu.economy;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class EconomyService {

    private EconomyService() {
    }

    public static boolean isAvailable() {
        return economy() != null;
    }

    public static double getBalance(OfflinePlayer player) {
        Economy economy = economy();
        return economy != null ? economy.getBalance(player) : 0;
    }

    private static Economy economy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return null;
        }
        try {
            RegisteredServiceProvider<Economy> provider = Bukkit.getServicesManager().getRegistration(Economy.class);
            return provider != null ? provider.getProvider() : null;
        } catch (NoClassDefFoundError e) {
            return null;
        }
    }
}
