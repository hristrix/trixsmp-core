package net.trixsmp.menu.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.homes.Home;
import net.trixsmp.menu.homes.HomeManager;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public final class HomeCommand implements BasicCommand {

    private static final String DEFAULT_NAME = "home";

    private final TrixSMPPlugin plugin;
    private final String label;

    public HomeCommand(TrixSMPPlugin plugin, String label) {
        this.plugin = plugin;
        this.label = label;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("This command can only be used in-game.", NamedTextColor.RED));
            return;
        }

        HomeManager homeManager = plugin.getHomeManager();
        String name = args.length > 0 ? args[0] : DEFAULT_NAME;

        switch (label) {
            case "sethome" -> {
                boolean created = homeManager.setHome(player.getUniqueId(), Home.fromLocation(name, player.getLocation()));
                if (created) {
                    player.sendMessage(Component.text("Saved home '" + name + "'.", NamedTextColor.GREEN));
                } else {
                    player.sendMessage(Component.text("You have reached the maximum number of homes (" + HomeManager.MAX_HOMES + ").", NamedTextColor.RED));
                }
            }
            case "home" -> {
                Map<String, Home> homes = homeManager.getHomes(player.getUniqueId());
                Home home = homes.get(name);
                if (home == null) {
                    player.sendMessage(Component.text("You don't have a home named '" + name + "'.", NamedTextColor.RED));
                    return;
                }
                Location location = home.toLocation();
                if (location == null) {
                    player.sendMessage(Component.text("That home's world is not loaded.", NamedTextColor.RED));
                    return;
                }
                player.teleport(location);
                player.sendMessage(Component.text("Teleported to '" + name + "'.", NamedTextColor.GREEN));
            }
            case "delhome" -> {
                boolean removed = homeManager.deleteHome(player.getUniqueId(), name);
                if (removed) {
                    player.sendMessage(Component.text("Deleted home '" + name + "'.", NamedTextColor.GREEN));
                } else {
                    player.sendMessage(Component.text("You don't have a home named '" + name + "'.", NamedTextColor.RED));
                }
            }
            case "homes" -> {
                Map<String, Home> homes = homeManager.getHomes(player.getUniqueId());
                if (homes.isEmpty()) {
                    player.sendMessage(Component.text("You don't have any homes set.", NamedTextColor.YELLOW));
                } else {
                    player.sendMessage(Component.text("Your homes: " + String.join(", ", homes.keySet()), NamedTextColor.AQUA));
                }
            }
            default -> {
            }
        }
    }
}
