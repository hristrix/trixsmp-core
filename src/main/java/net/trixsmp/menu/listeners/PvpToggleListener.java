package net.trixsmp.menu.listeners;

import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class PvpToggleListener implements Listener {

    private final TrixSMPPlugin plugin;

    public PvpToggleListener(TrixSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null) {
            return;
        }
        boolean victimAllowsPvp = plugin.getSettingsManager().get(victim.getUniqueId()).isPvp();
        boolean attackerAllowsPvp = plugin.getSettingsManager().get(attacker.getUniqueId()).isPvp();
        if (!victimAllowsPvp || !attackerAllowsPvp) {
            event.setCancelled(true);
        }
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
            return player;
        }
        return null;
    }
}
