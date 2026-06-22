package net.trixsmp.menu.module;

import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.commands.MenuCommand;

public final class MenuModule implements Module {

    @Override
    public void onEnable(TrixSMPPlugin plugin) {
        plugin.registerCommand("menu", new MenuCommand());
    }
}
