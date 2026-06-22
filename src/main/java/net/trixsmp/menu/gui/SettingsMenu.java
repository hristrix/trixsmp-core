package net.trixsmp.menu.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import org.bukkit.entity.Player;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.economy.EconomyService;
import net.trixsmp.menu.settings.MessageScope;
import net.trixsmp.menu.settings.PlayerSettings;

/**
 * The settings dialog is a flat list of collapsible groups. To add a new group, add one
 * entry to {@link #GROUPS} with a key, a label, and a function that builds its sub-buttons.
 * Only one group is expanded per player at a time (accordion behaviour).
 */
public final class SettingsMenu extends BaseMenu {

    private static final List<Group> GROUPS = List.of(
            new Group("chat", "Chat", SettingsMenu::chatButtons),
            new Group("pvp", "PvP", SettingsMenu::pvpButtons),
            new Group("notifications", "Notifications", SettingsMenu::comingSoon),
            new Group("visuals", "Visuals", SettingsMenu::comingSoon),
            new Group("privacy", "Privacy", SettingsMenu::comingSoon),
            new Group("scoreboard", "Scoreboard", SettingsMenu::scoreboardButtons),
            new Group("general", "General", SettingsMenu::comingSoon)
    );

    private SettingsMenu() {
    }

    private record Group(String key, String label, BiFunction<TrixSMPPlugin, Player, List<ActionButton>> items) {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player player) {
        String expanded = plugin.getSettingsManager().getExpandedGroup(player.getUniqueId());

        List<ActionButton> actions = new ArrayList<>();
        for (Group group : GROUPS) {
            actions.add(groupButton(group, expanded, plugin, player));
            if (group.key().equals(expanded)) {
                actions.addAll(group.items().apply(plugin, player));
            }
        }

        return dialog(Component.text("Settings"),
                DialogType.multiAction(actions, null, 1));
    }

    // --- group sub-button builders -------------------------------------------------------

    private static List<ActionButton> chatButtons(TrixSMPPlugin plugin, Player player) {
        PlayerSettings settings = plugin.getSettingsManager().get(player.getUniqueId());
        return List.of(
                toggleButton("Public Chat", settings.isPublicChat(), settings::setPublicChat, plugin, player),
                scopeButton("Private Messages", settings.getPrivateMessagesScope(), settings::setPrivateMessagesScope, plugin, player),
                toggleButton("Server Messages", settings.isServerMessages(), settings::setServerMessages, plugin, player),
                scopeButton("Death Messages", settings.getDeathMessagesScope(), settings::setDeathMessagesScope, plugin, player),
                scopeButton("Advancement Messages", settings.getAdvancementMessagesScope(), settings::setAdvancementMessagesScope, plugin, player),
                scopeButton("Join/Leave Messages", settings.getJoinLeaveMessagesScope(), settings::setJoinLeaveMessagesScope, plugin, player)
        );
    }

    private static List<ActionButton> pvpButtons(TrixSMPPlugin plugin, Player player) {
        PlayerSettings settings = plugin.getSettingsManager().get(player.getUniqueId());
        return List.of(toggleButton("PvP", settings.isPvp(), settings::setPvp, plugin, player));
    }

    private static List<ActionButton> scoreboardButtons(TrixSMPPlugin plugin, Player player) {
        PlayerSettings settings = plugin.getSettingsManager().get(player.getUniqueId());
        Runnable refresh = () -> plugin.getScoreboardManager().refresh(player);

        List<ActionButton> buttons = new ArrayList<>();
        buttons.add(toggleButton("Scoreboard", settings.isScoreboardEnabled(), settings::setScoreboardEnabled, plugin, player, refresh));
        if (EconomyService.isAvailable()) {
            buttons.add(toggleButton("Show Money", settings.isScoreboardShowMoney(), settings::setScoreboardShowMoney, plugin, player, refresh));
        }
        buttons.add(toggleButton("Show Kills", settings.isScoreboardShowKills(), settings::setScoreboardShowKills, plugin, player, refresh));
        buttons.add(toggleButton("Show Deaths", settings.isScoreboardShowDeaths(), settings::setScoreboardShowDeaths, plugin, player, refresh));
        buttons.add(toggleButton("Show Playtime", settings.isScoreboardShowPlaytime(), settings::setScoreboardShowPlaytime, plugin, player, refresh));
        return buttons;
    }

    private static List<ActionButton> comingSoon(TrixSMPPlugin plugin, Player player) {
        return List.of(MenuUtil.comingSoonButton("Coming Soon"));
    }

    // --- shared button widgets -------------------------------------------------------------

    private static ActionButton groupButton(Group group, String expanded, TrixSMPPlugin plugin, Player player) {
        boolean isExpanded = group.key().equals(expanded);
        Component arrow = Component.text(isExpanded ? "▼ " : "▶ ", NamedTextColor.YELLOW);
        return ActionButton.builder(arrow.append(Component.text(group.label())))
                .action(DialogAction.customClick((view, audience) -> {
                    plugin.getSettingsManager().setExpandedGroup(player.getUniqueId(), isExpanded ? null : group.key());
                    audience.showDialog(build(plugin, player));
                }, REUSABLE))
                .build();
    }

    private interface BooleanSetter {
        void set(boolean value);
    }

    private static ActionButton toggleButton(String label, boolean current, BooleanSetter setter,
                                              TrixSMPPlugin plugin, Player player) {
        return toggleButton(label, current, setter, plugin, player, null);
    }

    private static ActionButton toggleButton(String label, boolean current, BooleanSetter setter,
                                              TrixSMPPlugin plugin, Player player, Runnable onChange) {
        Component valueComponent = current
                ? Component.text("ON", NamedTextColor.GREEN)
                : Component.text("OFF", NamedTextColor.RED);
        return ActionButton.builder(Component.text(label + ": ").append(valueComponent))
                .action(DialogAction.customClick((view, audience) -> {
                    setter.set(!current);
                    plugin.getSettingsManager().save();
                    if (onChange != null) {
                        onChange.run();
                    }
                    audience.showDialog(build(plugin, player));
                }, REUSABLE))
                .build();
    }

    private interface ScopeSetter {
        void set(MessageScope scope);
    }

    private static ActionButton scopeButton(String label, MessageScope current, ScopeSetter setter,
                                             TrixSMPPlugin plugin, Player player) {
        return ActionButton.builder(Component.text(label + ": ")
                        .append(Component.text(current.label(), NamedTextColor.YELLOW)))
                .action(DialogAction.customClick((view, audience) -> {
                    setter.set(current.next());
                    plugin.getSettingsManager().save();
                    audience.showDialog(build(plugin, player));
                }, REUSABLE))
                .build();
    }
}
