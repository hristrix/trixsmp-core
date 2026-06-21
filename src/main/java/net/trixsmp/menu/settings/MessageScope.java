package net.trixsmp.menu.settings;

public enum MessageScope {
    EVERYONE,
    FRIENDS_FOLLOWED,
    OFF;

    public MessageScope next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String label() {
        return switch (this) {
            case EVERYONE -> "Everyone";
            case FRIENDS_FOLLOWED -> "Friends/Followed";
            case OFF -> "Off";
        };
    }
}
