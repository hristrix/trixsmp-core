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
import net.trixsmp.menu.economy.EconomyService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class StatsMenu {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private StatsMenu() {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player searcher) {
        ActionButton myProfile = ActionButton.builder(Component.text("My Stats", NamedTextColor.AQUA))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(profileDialog(plugin, searcher, searcher)), REUSABLE))
                .build();

        ActionButton viewProfile = ActionButton.builder(Component.text("View Profile", NamedTextColor.GREEN))
                .action(DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    String name = view.getText("name");
                    if (name == null || name.isBlank()) {
                        audience.showDialog(build(plugin, searcher));
                        return;
                    }
                    OfflinePlayer target = Bukkit.getOfflinePlayer(name.trim());
                    if (!target.hasPlayedBefore() && !target.isOnline()) {
                        p.sendMessage(Component.text("That player has never played on this server.", NamedTextColor.RED));
                        audience.showDialog(build(plugin, searcher));
                        return;
                    }
                    audience.showDialog(profileDialog(plugin, searcher, target));
                }, REUSABLE))
                .build();

        ActionButton back = ActionButton.builder(Component.text("Back"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(MainMenu.build()), REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Player Stats"))
                        .body(List.of(DialogBody.item(new ItemStack(Material.SPYGLASS))
                                .showTooltip(false)
                                .build()))
                        .inputs(List.of(DialogInput.text("name", Component.text("Player Name"))
                                .build()))
                        .build())
                .type(DialogType.multiAction(List.of(myProfile, viewProfile, back), null, 1)));
    }

    private static Dialog profileDialog(TrixSMPPlugin plugin, Player searcher, OfflinePlayer target) {
        Material indicator = target.isOnline() ? Material.LIME_CONCRETE : Material.RED_CONCRETE;

        int kills = target.getStatistic(Statistic.PLAYER_KILLS);
        int deaths = target.getStatistic(Statistic.DEATHS);
        int mobKills = target.getStatistic(Statistic.MOB_KILLS);
        long playTicks = target.getStatistic(Statistic.PLAY_ONE_MINUTE);
        long blocksBroken = totalBlocksMined(target);
        long blocksPlaced = plugin.getStatsManager().getBlocksPlaced(target.getUniqueId());

        List<DialogBody> body = new ArrayList<>();
        body.add(DialogBody.item(new ItemStack(indicator))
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
                    Component.text("Money: $" + formatCompact(EconomyService.getBalance(target)), NamedTextColor.GRAY)));
        }
        body.add(DialogBody.plainMessage(Component.text("Kills: " + formatCompact(kills), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Deaths: " + formatCompact(deaths), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Playtime: " + formatPlaytime(playTicks), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Blocks Placed: " + formatCompact(blocksPlaced), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Blocks Broken: " + formatCompact(blocksBroken), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Mob Kills: " + formatCompact(mobKills), NamedTextColor.GRAY)));

        ActionButton search = ActionButton.builder(Component.text("Find Player"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, searcher)), REUSABLE))
                .build();

        ActionButton back = ActionButton.builder(Component.text("Main Menu"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(MainMenu.build()), REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text(target.getName() == null ? "Unknown" : target.getName()))
                        .body(body)
                        .build())
                .type(DialogType.multiAction(List.of(search, back), null, 2)));
    }

    private static long totalBlocksMined(OfflinePlayer target) {
        long total = 0;
        for (Material material : Material.values()) {
            if (material.isBlock() && !material.isLegacy()) {
                total += target.getStatistic(Statistic.MINE_BLOCK, material);
            }
        }
        return total;
    }

    private static String formatCompact(double value) {
        double absolute = Math.abs(value);
        if (absolute >= 1_000_000_000) {
            return String.format(Locale.ROOT, "%.1fB", value / 1_000_000_000);
        }
        if (absolute >= 1_000_000) {
            return String.format(Locale.ROOT, "%.1fM", value / 1_000_000);
        }
        if (absolute >= 1_000) {
            return String.format(Locale.ROOT, "%.1fK", value / 1_000);
        }
        return String.format(Locale.ROOT, "%.0f", value);
    }

    private static String formatPlaytime(long ticks) {
        long totalMinutes = ticks / 20 / 60;
        long days = totalMinutes / (24 * 60);
        long hours = totalMinutes / 60 % 24;
        long minutes = totalMinutes % 60;
        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        }
        return hours + "h " + minutes + "m";
    }
}
