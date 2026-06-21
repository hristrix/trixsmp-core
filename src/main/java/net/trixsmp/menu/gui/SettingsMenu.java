package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.settings.MessageScope;
import net.trixsmp.menu.settings.PlayerSettings;
import net.trixsmp.menu.settings.SettingsManager;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public final class SettingsMenu {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private SettingsMenu() {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player player) {
        UUID id = player.getUniqueId();
        SettingsManager settingsManager = plugin.getSettingsManager();
        PlayerSettings settings = settingsManager.get(id);

        List<ActionButton> actions = List.of(
                toggleButton("Public Chat", settings.isPublicChat(), v -> settings.setPublicChat(v), plugin, player, settingsManager),
                scopeButton("Private Messages", settings.getPrivateMessagesScope(), settings::setPrivateMessagesScope, plugin, player, settingsManager),
                toggleButton("Server Messages", settings.isServerMessages(), v -> settings.setServerMessages(v), plugin, player, settingsManager),
                scopeButton("Death Messages", settings.getDeathMessagesScope(), settings::setDeathMessagesScope, plugin, player, settingsManager),
                scopeButton("Advancement Messages", settings.getAdvancementMessagesScope(), settings::setAdvancementMessagesScope, plugin, player, settingsManager),
                scopeButton("Join/Leave Messages", settings.getJoinLeaveMessagesScope(), settings::setJoinLeaveMessagesScope, plugin, player, settingsManager),
                toggleButton("PvP", settings.isPvp(), v -> settings.setPvp(v), plugin, player, settingsManager),
                MenuUtil.comingSoonButton("Notifications"),
                MenuUtil.comingSoonButton("Visuals"),
                MenuUtil.comingSoonButton("Privacy"),
                MenuUtil.comingSoonButton("Scoreboard"),
                MenuUtil.comingSoonButton("General")
        );

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Settings"))
                        .body(List.of(DialogBody.plainMessage(Component.text("Chat", NamedTextColor.GRAY))))
                        .build())
                .type(DialogType.multiAction(actions, null, 1)));
    }

    private interface BooleanSetter {
        void set(boolean value);
    }

    private static ActionButton toggleButton(String label, boolean current, BooleanSetter setter,
                                              TrixSMPPlugin plugin, Player player, SettingsManager settingsManager) {
        Component valueComponent = current
                ? Component.text("ON", NamedTextColor.GREEN)
                : Component.text("OFF", NamedTextColor.RED);
        return ActionButton.builder(Component.text(label + ": ").append(valueComponent))
                .action(DialogAction.customClick((view, audience) -> {
                    setter.set(!current);
                    settingsManager.save();
                    audience.showDialog(build(plugin, player));
                }, REUSABLE))
                .build();
    }

    private interface ScopeSetter {
        void set(MessageScope scope);
    }

    private static ActionButton scopeButton(String label, MessageScope current, ScopeSetter setter,
                                             TrixSMPPlugin plugin, Player player, SettingsManager settingsManager) {
        return ActionButton.builder(Component.text(label + ": ")
                        .append(Component.text(current.label(), NamedTextColor.YELLOW)))
                .action(DialogAction.customClick((view, audience) -> {
                    setter.set(current.next());
                    settingsManager.save();
                    audience.showDialog(build(plugin, player));
                }, REUSABLE))
                .build();
    }
}
