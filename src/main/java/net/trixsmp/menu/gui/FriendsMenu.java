package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.economy.EconomyService;
import net.trixsmp.menu.friends.FriendManager;
import net.trixsmp.menu.friends.FriendPermissions;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class FriendsMenu extends BaseMenu {

    private enum FilterMode {
        ALL, FRIENDS, FOLLOWING, FOLLOWERS;

        FilterMode next() {
            return values()[(ordinal() + 1) % values().length];
        }

        String label() {
            return switch (this) {
                case ALL -> "All";
                case FRIENDS -> "Friends";
                case FOLLOWING -> "Following";
                case FOLLOWERS -> "Followers";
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
        UUID playerId = player.getUniqueId();
        Set<UUID> shown = shownPlayers(friendManager, playerId, filter);

        List<ActionButton> actions = new ArrayList<>();
        actions.add(filterButton(plugin, player, filter, query));
        actions.add(searchButton(plugin, player, filter, query));

        for (UUID targetId : shown) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetId);
            String name = target.getName();
            if (name == null) {
                continue;
            }
            if (!query.isEmpty() && !name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) {
                continue;
            }
            actions.add(friendEntryButton(plugin, player, filter, query, targetId, name, target.isOnline()));
        }

        actions.add(followButton(plugin, player, filter, query));

        return dialog(Component.text("Friends"),
                List.of(DialogBody.plainMessage(
                        Component.text(filter.label() + ": " + shown.size() + " player(s)", NamedTextColor.GRAY))),
                DialogType.multiAction(actions, null, 2));
    }

    private static Set<UUID> shownPlayers(FriendManager friendManager, UUID playerId, FilterMode filter) {
        return switch (filter) {
            case FRIENDS -> friendManager.getFriends(playerId);
            case FOLLOWING -> friendManager.getFollowing(playerId);
            case FOLLOWERS -> friendManager.getFollowers(playerId);
            case ALL -> {
                Set<UUID> all = new LinkedHashSet<>(friendManager.getFollowing(playerId));
                all.addAll(friendManager.getFollowers(playerId));
                yield all;
            }
        };
    }

    private static ActionButton filterButton(TrixSMPPlugin plugin, Player player, FilterMode filter, String query) {
        return ActionButton.builder(Component.text("Filter: " + filter.label()))
                .tooltip(filterTooltip(filter))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, player, filter.next(), query)), REUSABLE))
                .build();
    }

    private static Component filterTooltip(FilterMode current) {
        Component tooltip = Component.text("Click to change", NamedTextColor.YELLOW);
        for (FilterMode mode : FilterMode.values()) {
            tooltip = tooltip.append(Component.newline()).append(Component.text(
                    (mode == current ? "- " : "  ") + mode.label(),
                    mode == current ? NamedTextColor.WHITE : NamedTextColor.GRAY));
        }
        return tooltip;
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

        return dialog(Component.text("Search Friends"),
                null,
                List.of(DialogInput.text("query", Component.text("Name contains"))
                        .initial(currentQuery)
                        .build()),
                DialogType.multiAction(List.of(apply, clear), null, 2));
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

        return dialog(Component.text("Follow a Player"),
                null,
                List.of(DialogInput.text("name", Component.text("Player name"))
                        .build()),
                DialogType.multiAction(List.of(submit), null, 1));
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
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetId);

        int kills = target.getStatistic(Statistic.PLAYER_KILLS);
        int deaths = target.getStatistic(Statistic.DEATHS);
        long playTicks = target.getStatistic(Statistic.PLAY_ONE_MINUTE);

        List<DialogBody> body = new ArrayList<>();
        body.add(DialogBody.item(skullItem(target))
                .showTooltip(false)
                .showDecorations(false)
                .width(16)
                .height(16)
                .build());
        body.add(DialogBody.plainMessage(Component.text(
                target.isOnline() ? "Online" : "Offline",
                target.isOnline() ? NamedTextColor.GREEN : NamedTextColor.RED)));
        if (EconomyService.isAvailable()) {
            body.add(DialogBody.plainMessage(
                    Component.text("Money: $" + MenuUtil.formatCompact(EconomyService.getBalance(target)), NamedTextColor.GRAY)));
        }
        body.add(DialogBody.plainMessage(Component.text("Kills: " + MenuUtil.formatCompact(kills), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Deaths: " + MenuUtil.formatCompact(deaths), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Playtime: " + MenuUtil.formatPlaytime(playTicks), NamedTextColor.GRAY)));

        List<ActionButton> actions = new ArrayList<>();
        actions.add(ActionButton.builder(Component.text("Unfollow", NamedTextColor.RED))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player p) {
                        plugin.getFriendManager().unfollow(p.getUniqueId(), targetId);
                        p.sendMessage(Component.text("Unfollowed " + name + ".", NamedTextColor.RED));
                    }
                    audience.showDialog(build(plugin, player, filter, query));
                }, REUSABLE))
                .build());
        if (plugin.getFriendManager().getFriends(player.getUniqueId()).contains(targetId)) {
            actions.add(ActionButton.builder(Component.text("Edit"))
                    .tooltip(Component.text("Set what " + name + " can do"))
                    .action(DialogAction.customClick((view, audience) ->
                            audience.showDialog(permissionsDialog(plugin, player, filter, query, targetId, name)), REUSABLE))
                    .build());
        }
        actions.add(ActionButton.builder(Component.text("Back"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, player, filter, query)), REUSABLE))
                .build());

        return dialog(Component.text(name), body, DialogType.multiAction(actions, null, 2));
    }

    private static Dialog permissionsDialog(TrixSMPPlugin plugin, Player player, FilterMode filter, String query,
                                             UUID targetId, String name) {
        FriendPermissions permissions = plugin.getFriendManager().getPermissions(player.getUniqueId(), targetId);

        List<ActionButton> actions = new ArrayList<>();
        actions.add(ActionButton.builder(Component.text("Unfollow", NamedTextColor.RED))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player p) {
                        plugin.getFriendManager().unfollow(p.getUniqueId(), targetId);
                        p.sendMessage(Component.text("Unfollowed " + name + ".", NamedTextColor.RED));
                    }
                    audience.showDialog(build(plugin, player, filter, query));
                }, REUSABLE))
                .build());
        actions.add(permissionToggle("See Activity", permissions.isSeeActivity(), permissions::setSeeActivity,
                plugin, player, filter, query, targetId, name));
        actions.add(permissionToggle("See Transactions", permissions.isSeeTransactions(), permissions::setSeeTransactions,
                plugin, player, filter, query, targetId, name));
        actions.add(permissionToggle("Can Message", permissions.isCanMessage(), permissions::setCanMessage,
                plugin, player, filter, query, targetId, name));
        actions.add(permissionToggle("Can Teleport Request", permissions.isCanTeleportRequest(), permissions::setCanTeleportRequest,
                plugin, player, filter, query, targetId, name));
        actions.add(permissionToggle("Auto Accept TPAs", permissions.isAutoAcceptTpa(), permissions::setAutoAcceptTpa,
                plugin, player, filter, query, targetId, name));
        actions.add(permissionToggle("Can Pay You", permissions.isCanPayYou(), permissions::setCanPayYou,
                plugin, player, filter, query, targetId, name));
        actions.add(ActionButton.builder(Component.text("Back"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(friendEntryDialog(plugin, player, filter, query, targetId, name)), REUSABLE))
                .build());

        return dialog(Component.text(name + " - Permissions"), DialogType.multiAction(actions, null, 1));
    }

    private interface PermissionSetter {
        void set(boolean value);
    }

    private static ActionButton permissionToggle(String label, boolean current, PermissionSetter setter,
                                                   TrixSMPPlugin plugin, Player player, FilterMode filter, String query,
                                                   UUID targetId, String name) {
        Component valueComponent = current
                ? Component.text("ON", NamedTextColor.GREEN)
                : Component.text("OFF", NamedTextColor.RED);
        return ActionButton.builder(Component.text(label + ": ").append(valueComponent))
                .action(DialogAction.customClick((view, audience) -> {
                    setter.set(!current);
                    plugin.getFriendManager().save();
                    audience.showDialog(permissionsDialog(plugin, player, filter, query, targetId, name));
                }, REUSABLE))
                .build();
    }
}
