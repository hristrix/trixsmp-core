package net.trixsmp.menu.listeners;

import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public final class BlockPlaceListener implements Listener {

    private final TrixSMPPlugin plugin;

    public BlockPlaceListener(TrixSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        plugin.getStatsManager().incrementBlocksPlaced(event.getPlayer().getUniqueId());
    }
}
