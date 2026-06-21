package net.trixsmp.menu.homes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public record Home(String name, Material icon, String world, double x, double y, double z, float yaw, float pitch) {

    public static final Material DEFAULT_ICON = Material.OAK_DOOR;

    public static Home fromLocation(String name, Location location) {
        return fromLocation(name, DEFAULT_ICON, location);
    }

    public static Home fromLocation(String name, Material icon, Location location) {
        return new Home(
                name,
                icon,
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
    }

    public Home withName(String newName) {
        return new Home(newName, icon, world, x, y, z, yaw, pitch);
    }

    public Home withIcon(Material newIcon) {
        return new Home(name, newIcon, world, x, y, z, yaw, pitch);
    }

    public Location toLocation() {
        World w = Bukkit.getWorld(world);
        if (w == null) {
            return null;
        }
        return new Location(w, x, y, z, yaw, pitch);
    }

    public void writeTo(ConfigurationSection section) {
        section.set("icon", icon.name());
        section.set("world", world);
        section.set("x", x);
        section.set("y", y);
        section.set("z", z);
        section.set("yaw", yaw);
        section.set("pitch", pitch);
    }

    public static Home readFrom(String name, ConfigurationSection section) {
        Material icon = DEFAULT_ICON;
        String iconName = section.getString("icon");
        if (iconName != null) {
            Material parsed = Material.matchMaterial(iconName);
            if (parsed != null) {
                icon = parsed;
            }
        }
        return new Home(
                name,
                icon,
                section.getString("world"),
                section.getDouble("x"),
                section.getDouble("y"),
                section.getDouble("z"),
                (float) section.getDouble("yaw"),
                (float) section.getDouble("pitch")
        );
    }
}
