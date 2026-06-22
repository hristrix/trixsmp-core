package net.trixsmp.menu.listeners;

import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public final class BlockBreakListener implements Listener {

    private final TrixSMPPlugin plugin;

    public BlockBreakListener(TrixSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        plugin.getStatsManager().incrementBlocksBroken(event.getPlayer().getUniqueId());
    }
}
