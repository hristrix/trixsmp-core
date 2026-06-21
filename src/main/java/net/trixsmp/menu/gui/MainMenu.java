package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.DialogRegistryEntry;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.trixsmp.menu.TrixSMPPlugin;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class MainMenu {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private MainMenu() {
    }

    public static Dialog build() {
        return Dialog.create(factory -> configure(factory.empty()));
    }

    public static DialogRegistryEntry.Builder configure(DialogRegistryEntry.Builder builder) {
        return builder
                .base(DialogBase.builder(Component.text("Trix SMP")).build())
                .type(DialogType.multiAction(List.of(
                        homesButton(),
                        MenuUtil.comingSoonButton("RTP"),
                        auctionButton(),
                        MenuUtil.comingSoonButton("Quick Buy"),
                        friendsButton(),
                        MenuUtil.comingSoonButton("Orders"),
                        MenuUtil.comingSoonButton("Shard Shop"),
                        MenuUtil.comingSoonButton("Sell"),
                        MenuUtil.comingSoonButton("Pay"),
                        MenuUtil.comingSoonButton("Teleport"),
                        statsButton(),
                        MenuUtil.comingSoonButton("Leaderboards"),
                        settingsButton()
                ), null, 2));
    }

    private static ActionButton homesButton() {
        return ActionButton.builder(Component.text("Homes"))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player player) {
                        TrixSMPPlugin plugin = JavaPlugin.getPlugin(TrixSMPPlugin.class);
                        player.showDialog(HomesMenu.build(plugin, player));
                    }
                }, REUSABLE))
                .build();
    }

    private static ActionButton friendsButton() {
        return ActionButton.builder(Component.text("Friends"))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player player) {
                        TrixSMPPlugin plugin = JavaPlugin.getPlugin(TrixSMPPlugin.class);
                        player.showDialog(FriendsMenu.build(plugin, player));
                    }
                }, REUSABLE))
                .build();
    }

    private static ActionButton auctionButton() {
        return ActionButton.builder(Component.text("Auction"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(AuctionsMenu.build()), REUSABLE))
                .build();
    }

    private static ActionButton statsButton() {
        return ActionButton.builder(Component.text("Stats"))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player player) {
                        TrixSMPPlugin plugin = JavaPlugin.getPlugin(TrixSMPPlugin.class);
                        player.showDialog(StatsMenu.build(plugin, player));
                    }
                }, REUSABLE))
                .build();
    }

    private static ActionButton settingsButton() {
        return ActionButton.builder(Component.text("Settings"))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player player) {
                        TrixSMPPlugin plugin = JavaPlugin.getPlugin(TrixSMPPlugin.class);
                        player.showDialog(SettingsMenu.build(plugin, player));
                    }
                }, REUSABLE))
                .build();
    }
}
