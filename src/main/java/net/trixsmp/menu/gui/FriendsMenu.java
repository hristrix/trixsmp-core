package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.friends.FriendManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class FriendsMenu {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private enum FilterMode {
        ALL, ONLINE, OFFLINE;

        FilterMode next() {
            return values()[(ordinal() + 1) % values().length];
        }

        String label() {
            return switch (this) {
                case ALL -> "All";
                case ONLINE -> "Online";
                case OFFLINE -> "Offline";
            };
        }
    }

    private FriendsMenu() {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player player) {
        return build(plugin, player, FilterMode.ALL, "");
    }

    private static Dialog build(TrixSMPPlugin plugin, Player player, FilterMode filter, String query) {
        FriendManager friendManager = plugin.getFriendManager();
        Set<UUID> following = friendManager.getFollowing(player.getUniqueId());

        List<ActionButton> actions = new ArrayList<>();
        actions.add(filterButton(plugin, player, filter, query));
        actions.add(searchButton(plugin, player, filter, query));

        for (UUID targetId : following) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetId);
            String name = target.getName();
            if (name == null) {
                continue;
            }
            boolean online = target.isOnline();
            if (filter == FilterMode.ONLINE && !online) {
                continue;
            }
            if (filter == FilterMode.OFFLINE && online) {
                continue;
            }
            if (!query.isEmpty() && !name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) {
                continue;
            }
            actions.add(friendEntryButton(plugin, player, filter, query, targetId, name, online));
        }

        actions.add(followButton(plugin, player, filter, query));

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Friends"))
                        .body(List.of(DialogBody.plainMessage(
                                Component.text("Following " + following.size() + " player(s)", NamedTextColor.GRAY))))
                        .build())
                .type(DialogType.multiAction(actions, null, 2)));
    }

    private static ActionButton filterButton(TrixSMPPlugin plugin, Player player, FilterMode filter, String query) {
        return ActionButton.builder(Component.text("Filter: " + filter.label()))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, player, filter.next(), query)), REUSABLE))
                .build();
    }

    private static ActionButton searchButton(TrixSMPPlugin plugin, Player player, FilterMode filter, String query) {
        return ActionButton.builder(Component.text(query.isEmpty() ? "Search" : "Search: " + query))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(searchDialog(plugin, player, filter, query)), REUSABLE))
                .build();
    }

    private static Dialog searchDialog(TrixSMPPlugin plugin, Player player, FilterMode filter, String currentQuery) {
        ActionButton apply = ActionButton.builder(Component.text("Search"))
                .action(DialogAction.customClick((view, audience) -> {
                    String query = view.getText("query");
                    audience.showDialog(build(plugin, player, filter, query == null ? "" : query.trim()));
                }, REUSABLE))
                .build();
        ActionButton clear = ActionButton.builder(Component.text("Clear"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, player, filter, "")), REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Search Friends"))
                        .inputs(List.of(DialogInput.text("query", Component.text("Name contains"))
                                .initial(currentQuery)
                                .build()))
                        .build())
                .type(DialogType.multiAction(List.of(apply, clear), null, 2)));
    }

    private static ActionButton followButton(TrixSMPPlugin plugin, Player player, FilterMode filter, String query) {
        return ActionButton.builder(Component.text("+ Follow", NamedTextColor.GREEN))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(followDialog(plugin, player, filter, query)), REUSABLE))
                .build();
    }

    private static Dialog followDialog(TrixSMPPlugin plugin, Player player, FilterMode filter, String query) {
        ActionButton submit = ActionButton.builder(Component.text("Follow"))
                .action(DialogAction.customClick((view, audience) -> {
                    String name = view.getText("name");
                    if (!(audience instanceof Player p) || name == null || name.isBlank()) {
                        return;
                    }
                    OfflinePlayer target = Bukkit.getOfflinePlayer(name.trim());
                    if (target.getUniqueId().equals(p.getUniqueId()) || target.getName() == null) {
                        p.sendMessage(Component.text("That player could not be found.", NamedTextColor.RED));
                        audience.showDialog(build(plugin, player, filter, query));
                        return;
                    }
                    boolean added = plugin.getFriendManager().follow(p.getUniqueId(), target.getUniqueId());
                    if (added) {
                        p.sendMessage(Component.text("You are now following " + target.getName() + ".", NamedTextColor.GREEN));
                    }
                    audience.showDialog(build(plugin, player, filter, query));
                }, REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Follow a Player"))
                        .inputs(List.of(DialogInput.text("name", Component.text("Player name"))
                                .build()))
                        .build())
                .type(DialogType.multiAction(List.of(submit), null, 1)));
    }

    private static ActionButton friendEntryButton(TrixSMPPlugin plugin, Player player, FilterMode filter, String query,
                                                    UUID targetId, String name, boolean online) {
        Component label = Component.text(name, online ? NamedTextColor.GREEN : NamedTextColor.GRAY);
        return ActionButton.builder(label)
                .tooltip(Component.text(online ? "Online" : "Offline"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(friendEntryDialog(plugin, player, filter, query, targetId, name)), REUSABLE))
                .build();
    }

    private static Dialog friendEntryDialog(TrixSMPPlugin plugin, Player player, FilterMode filter, String query,
                                              UUID targetId, String name) {
        ActionButton unfollow = ActionButton.builder(Component.text("Unfollow", NamedTextColor.RED))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player p) {
                        plugin.getFriendManager().unfollow(p.getUniqueId(), targetId);
                        p.sendMessage(Component.text("Unfollowed " + name + ".", NamedTextColor.RED));
                    }
                    audience.showDialog(build(plugin, player, filter, query));
                }, REUSABLE))
                .build();
        ActionButton back = ActionButton.builder(Component.text("Back"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, player, filter, query)), REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text(name)).build())
                .type(DialogType.multiAction(List.of(unfollow, back), null, 1)));
    }
}
