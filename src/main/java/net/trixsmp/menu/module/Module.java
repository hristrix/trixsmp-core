package net.trixsmp.menu.module;

import net.trixsmp.menu.TrixSMPPlugin;

/**
 * A self-contained feature. A module owns its own manager, listeners, commands, and
 * scheduled tasks, and is the only thing that needs to change when that feature grows.
 * Adding a new feature means writing one new Module and registering it in
 * {@link net.trixsmp.menu.TrixSMPPlugin#onEnable()} - nothing else in the plugin changes.
 */
public interface Module {

    void onEnable(TrixSMPPlugin plugin);

    default void onDisable() {
    }
}
